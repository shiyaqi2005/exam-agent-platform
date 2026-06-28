package com.examagent.note.service;

import com.examagent.common.exception.AppException;
import com.examagent.common.exception.ResourceNotFoundException;
import com.examagent.course.entity.Chapter;
import com.examagent.course.entity.Course;
import com.examagent.course.entity.KnowledgePoint;
import com.examagent.course.repository.ChapterRepository;
import com.examagent.course.repository.KnowledgePointRepository;
import com.examagent.course.service.CourseAuthorizationService;
import com.examagent.knowledgebase.entity.DocumentChunk;
import com.examagent.knowledgebase.repository.DocumentChunkRepository;
import com.examagent.note.dto.GenerateKnowledgeNoteRequest;
import com.examagent.note.dto.RegenerateKnowledgeNoteRequest;
import com.examagent.note.entity.KnowledgeNote;
import com.examagent.note.entity.KnowledgeNoteStatus;
import com.examagent.note.entity.KnowledgeNoteVersion;
import com.examagent.note.entity.NoteSourceChunk;
import com.examagent.note.prompts.KnowledgeNotePromptService;
import com.examagent.note.repository.KnowledgeNoteRepository;
import com.examagent.note.repository.KnowledgeNoteVersionRepository;
import com.examagent.note.repository.NoteSourceChunkRepository;
import com.examagent.note.vo.KnowledgeNoteDetailResponse;
import com.examagent.note.vo.KnowledgeNoteSummaryResponse;
import com.examagent.note.vo.KnowledgeNoteVersionResponse;
import com.examagent.note.vo.NoteSourceChunkResponse;
import com.examagent.retrieval.dto.RetrievalSearchRequest;
import com.examagent.retrieval.service.RetrievalQueryService;
import com.examagent.retrieval.vo.RetrievalChunkResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class KnowledgeNoteService {

    private static final int DEFAULT_TOP_K = 12;

    private final KnowledgeNoteRepository knowledgeNoteRepository;
    private final KnowledgeNoteVersionRepository knowledgeNoteVersionRepository;
    private final NoteSourceChunkRepository noteSourceChunkRepository;
    private final CourseAuthorizationService courseAuthorizationService;
    private final ChapterRepository chapterRepository;
    private final KnowledgePointRepository knowledgePointRepository;
    private final RetrievalQueryService retrievalQueryService;
    private final KnowledgeNotePromptService knowledgeNotePromptService;
    private final DocumentChunkRepository documentChunkRepository;
    private final ChatClient chatClient;

    public KnowledgeNoteService(KnowledgeNoteRepository knowledgeNoteRepository,
                                KnowledgeNoteVersionRepository knowledgeNoteVersionRepository,
                                NoteSourceChunkRepository noteSourceChunkRepository,
                                CourseAuthorizationService courseAuthorizationService,
                                ChapterRepository chapterRepository,
                                KnowledgePointRepository knowledgePointRepository,
                                RetrievalQueryService retrievalQueryService,
                                KnowledgeNotePromptService knowledgeNotePromptService,
                                DocumentChunkRepository documentChunkRepository,
                                ChatClient.Builder chatClientBuilder) {
        this.knowledgeNoteRepository = knowledgeNoteRepository;
        this.knowledgeNoteVersionRepository = knowledgeNoteVersionRepository;
        this.noteSourceChunkRepository = noteSourceChunkRepository;
        this.courseAuthorizationService = courseAuthorizationService;
        this.chapterRepository = chapterRepository;
        this.knowledgePointRepository = knowledgePointRepository;
        this.retrievalQueryService = retrievalQueryService;
        this.knowledgeNotePromptService = knowledgeNotePromptService;
        this.documentChunkRepository = documentChunkRepository;
        this.chatClient = chatClientBuilder.build();
    }

    @Transactional
    public KnowledgeNoteDetailResponse generate(Long userId, Long courseId, GenerateKnowledgeNoteRequest request) {
        Course course = courseAuthorizationService.requireMemberCourse(userId, courseId);
        Chapter chapter = requireChapter(courseId, request.chapterId());
        KnowledgePoint knowledgePoint = requireKnowledgePoint(courseId, request.knowledgePointId());
        validateScope(chapter, knowledgePoint);
        String retrievalQuery = buildRetrievalQuery(course, chapter, knowledgePoint);
        List<RetrievalChunkResponse> contexts = retrievalQueryService.ragContext(
                userId,
                new RetrievalSearchRequest(retrievalQuery, courseId, null, normalizeTopK(request.topK()), null)
        );

        String markdown = chatClient.prompt()
                .system(knowledgeNotePromptService.buildSystemPrompt())
                .user(knowledgeNotePromptService.buildUserPrompt(course, chapter, knowledgePoint, retrievalQuery, contexts))
                .call()
                .content();
        if (!StringUtils.hasText(markdown)) {
            throw new AppException("INVALID_MODEL_RESPONSE", "note", "Knowledge note generation returned empty content");
        }

        KnowledgeNote note = new KnowledgeNote();
        note.setCourse(course);
        note.setChapter(chapter);
        note.setKnowledgePoint(knowledgePoint);
        note.setTitle(resolveTitle(course, chapter, knowledgePoint, request.title()));
        note.setLatestVersionNo(1);
        note.setStatus(KnowledgeNoteStatus.ACTIVE);
        note = knowledgeNoteRepository.save(note);

        KnowledgeNoteVersion version = new KnowledgeNoteVersion();
        version.setNote(note);
        version.setVersionNo(1);
        version.setRetrievalQuery(retrievalQuery);
        version.setSourceChunkCount(contexts.size());
        version.setMarkdownContent(markdown);
        version = knowledgeNoteVersionRepository.save(version);

        saveSources(version, contexts);
        return get(userId, note.getId());
    }

    @Transactional
    public KnowledgeNoteDetailResponse regenerate(Long userId, Long noteId, RegenerateKnowledgeNoteRequest request) {
        KnowledgeNote note = requireOwnedNote(userId, noteId);
        Course course = note.getCourse();
        validateScope(note.getChapter(), note.getKnowledgePoint());
        String retrievalQuery = buildRetrievalQuery(course, note.getChapter(), note.getKnowledgePoint());
        List<RetrievalChunkResponse> contexts = retrievalQueryService.ragContext(
                userId,
                new RetrievalSearchRequest(retrievalQuery, course.getId(), null, normalizeTopK(request.topK()), null)
        );

        String markdown = chatClient.prompt()
                .system(knowledgeNotePromptService.buildSystemPrompt())
                .user(knowledgeNotePromptService.buildUserPrompt(
                        course,
                        note.getChapter(),
                        note.getKnowledgePoint(),
                        retrievalQuery,
                        contexts
                ))
                .call()
                .content();
        if (!StringUtils.hasText(markdown)) {
            throw new AppException("INVALID_MODEL_RESPONSE", "note", "Knowledge note regeneration returned empty content");
        }

        int nextVersion = note.getLatestVersionNo() + 1;
        note.setLatestVersionNo(nextVersion);
        KnowledgeNoteVersion version = new KnowledgeNoteVersion();
        version.setNote(note);
        version.setVersionNo(nextVersion);
        version.setRetrievalQuery(retrievalQuery);
        version.setSourceChunkCount(contexts.size());
        version.setMarkdownContent(markdown);
        version = knowledgeNoteVersionRepository.save(version);
        saveSources(version, contexts);
        return get(userId, noteId);
    }

    @Transactional(readOnly = true)
    public List<KnowledgeNoteSummaryResponse> list(Long userId, Long courseId) {
        courseAuthorizationService.requireMemberCourse(userId, courseId);
        return knowledgeNoteRepository.findByCourseIdOrderByUpdatedAtDesc(courseId)
                .stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public KnowledgeNoteDetailResponse get(Long userId, Long noteId) {
        KnowledgeNote note = requireOwnedNote(userId, noteId);
        KnowledgeNoteVersion version = knowledgeNoteVersionRepository.findFirstByNoteIdOrderByVersionNoDesc(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("note", "Knowledge note version not found: " + noteId));
        return toDetail(note, version);
    }

    @Transactional(readOnly = true)
    public List<KnowledgeNoteVersionResponse> listVersions(Long userId, Long noteId) {
        requireOwnedNote(userId, noteId);
        return knowledgeNoteVersionRepository.findByNoteIdOrderByVersionNoDesc(noteId)
                .stream()
                .map(this::toVersion)
                .toList();
    }

    private KnowledgeNote requireOwnedNote(Long userId, Long noteId) {
        KnowledgeNote note = knowledgeNoteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("note", "Knowledge note not found: " + noteId));
        courseAuthorizationService.requireMemberCourse(userId, note.getCourse().getId());
        return note;
    }

    private Chapter requireChapter(Long courseId, Long chapterId) {
        if (chapterId == null) {
            return null;
        }
        return chapterRepository.findByIdAndCourseId(chapterId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("note", "Chapter not found in course: " + chapterId));
    }

    private KnowledgePoint requireKnowledgePoint(Long courseId, Long knowledgePointId) {
        if (knowledgePointId == null) {
            return null;
        }
        return knowledgePointRepository.findByIdAndCourseId(knowledgePointId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "note",
                        "Knowledge point not found in course: " + knowledgePointId
                ));
    }

    private int normalizeTopK(Integer topK) {
        return topK != null ? topK : DEFAULT_TOP_K;
    }

    private void validateScope(Chapter chapter, KnowledgePoint knowledgePoint) {
        if (chapter != null
                && knowledgePoint != null
                && knowledgePoint.getChapter() != null
                && !knowledgePoint.getChapter().getId().equals(chapter.getId())) {
            throw new AppException(
                    "INVALID_NOTE_SCOPE",
                    "note",
                    "Knowledge point does not belong to the selected chapter"
            );
        }
    }

    private String buildRetrievalQuery(Course course, Chapter chapter, KnowledgePoint knowledgePoint) {
        List<String> parts = new ArrayList<>();
        parts.add(course.getTitle());
        if (chapter != null) {
            parts.add(chapter.getTitle());
        }
        if (knowledgePoint != null) {
            parts.add(knowledgePoint.getName());
        }
        parts.add("期末复习");
        parts.add("知识点总结");
        parts.add("高频考点");
        parts.add("易混淆概念");
        parts.add("公式");
        return String.join(" ", parts);
    }

    private String resolveTitle(Course course, Chapter chapter, KnowledgePoint knowledgePoint, String requestedTitle) {
        if (StringUtils.hasText(requestedTitle)) {
            return requestedTitle.trim();
        }
        if (knowledgePoint != null) {
            return course.getTitle() + " - " + knowledgePoint.getName() + " 复习笔记";
        }
        if (chapter != null) {
            return course.getTitle() + " - " + chapter.getTitle() + " 复习笔记";
        }
        return course.getTitle() + " - 课程总复习笔记";
    }

    private void saveSources(KnowledgeNoteVersion version, List<RetrievalChunkResponse> contexts) {
        Map<String, DocumentChunk> chunkMap = documentChunkRepository.findByChunkIdIn(
                contexts.stream().map(RetrievalChunkResponse::chunkId).toList()
        ).stream().collect(java.util.stream.Collectors.toMap(DocumentChunk::getChunkId, Function.identity()));

        int rank = 1;
        for (RetrievalChunkResponse context : contexts) {
            DocumentChunk chunk = chunkMap.get(context.chunkId());
            if (chunk == null) {
                continue;
            }
            NoteSourceChunk source = new NoteSourceChunk();
            source.setNoteVersion(version);
            source.setChunk(chunk);
            source.setRankNo(rank++);
            source.setScore(context.score() != null ? context.score() : 0.0);
            noteSourceChunkRepository.save(source);
        }
    }

    private KnowledgeNoteSummaryResponse toSummary(KnowledgeNote note) {
        return new KnowledgeNoteSummaryResponse(
                note.getId(),
                note.getCourse().getId(),
                note.getChapter() != null ? note.getChapter().getId() : null,
                note.getKnowledgePoint() != null ? note.getKnowledgePoint().getId() : null,
                note.getTitle(),
                note.getLatestVersionNo(),
                note.getStatus().name(),
                note.getCreatedAt(),
                note.getUpdatedAt()
        );
    }

    private KnowledgeNoteDetailResponse toDetail(KnowledgeNote note, KnowledgeNoteVersion latestVersion) {
        return new KnowledgeNoteDetailResponse(
                note.getId(),
                note.getCourse().getId(),
                note.getCourse().getTitle(),
                note.getChapter() != null ? note.getChapter().getId() : null,
                note.getChapter() != null ? note.getChapter().getTitle() : null,
                note.getKnowledgePoint() != null ? note.getKnowledgePoint().getId() : null,
                note.getKnowledgePoint() != null ? note.getKnowledgePoint().getName() : null,
                note.getTitle(),
                note.getLatestVersionNo(),
                note.getStatus().name(),
                note.getCreatedAt(),
                note.getUpdatedAt(),
                toVersion(latestVersion)
        );
    }

    private KnowledgeNoteVersionResponse toVersion(KnowledgeNoteVersion version) {
        List<NoteSourceChunkResponse> sources = noteSourceChunkRepository.findByNoteVersionIdOrderByRankNoAsc(version.getId())
                .stream()
                .map(source -> new NoteSourceChunkResponse(
                        source.getChunk().getChunkId(),
                        source.getScore(),
                        source.getChunk().getFile().getId(),
                        source.getChunk().getFile().getOriginalFileName(),
                        source.getChunk().getChapterTitle(),
                        source.getChunk().getPageNo(),
                        source.getChunk().getSlideNo(),
                        source.getChunk().getContent()
                ))
                .toList();
        return new KnowledgeNoteVersionResponse(
                version.getId(),
                version.getNote().getId(),
                version.getVersionNo(),
                version.getRetrievalQuery(),
                version.getSourceChunkCount(),
                version.getMarkdownContent(),
                version.getCreatedAt(),
                sources
        );
    }
}
