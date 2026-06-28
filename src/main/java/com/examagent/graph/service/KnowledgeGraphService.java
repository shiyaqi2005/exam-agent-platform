package com.examagent.graph.service;

import com.examagent.common.exception.AppException;
import com.examagent.common.exception.ResourceNotFoundException;
import com.examagent.course.entity.Chapter;
import com.examagent.course.entity.Course;
import com.examagent.course.entity.KnowledgePoint;
import com.examagent.course.entity.KnowledgePointEdge;
import com.examagent.course.repository.ChapterRepository;
import com.examagent.course.repository.KnowledgePointEdgeRepository;
import com.examagent.course.repository.KnowledgePointRepository;
import com.examagent.course.service.CourseAuthorizationService;
import com.examagent.graph.dto.GenerateKnowledgeGraphRequest;
import com.examagent.graph.entity.KnowledgeGraphStatus;
import com.examagent.graph.entity.KnowledgeGraphVersion;
import com.examagent.graph.prompts.KnowledgeGraphPromptService;
import com.examagent.graph.repository.KnowledgeGraphVersionRepository;
import com.examagent.graph.vo.KnowledgeGraphVersionResponse;
import com.examagent.graph.vo.MindmapResponse;
import com.examagent.retrieval.dto.RetrievalSearchRequest;
import com.examagent.retrieval.service.RetrievalQueryService;
import com.examagent.retrieval.vo.RetrievalChunkResponse;
import java.util.List;
import java.util.Set;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class KnowledgeGraphService {

    private static final int DEFAULT_TOP_K = 14;
    private static final String GRAPH_JSON_MARKER = "[GRAPH_JSON]";
    private static final String MERMAID_MARKER = "[MERMAID]";

    private final KnowledgeGraphVersionRepository knowledgeGraphVersionRepository;
    private final CourseAuthorizationService courseAuthorizationService;
    private final ChapterRepository chapterRepository;
    private final KnowledgePointRepository knowledgePointRepository;
    private final KnowledgePointEdgeRepository knowledgePointEdgeRepository;
    private final RetrievalQueryService retrievalQueryService;
    private final KnowledgeGraphPromptService knowledgeGraphPromptService;
    private final ChatClient chatClient;

    public KnowledgeGraphService(KnowledgeGraphVersionRepository knowledgeGraphVersionRepository,
                                 CourseAuthorizationService courseAuthorizationService,
                                 ChapterRepository chapterRepository,
                                 KnowledgePointRepository knowledgePointRepository,
                                 KnowledgePointEdgeRepository knowledgePointEdgeRepository,
                                 RetrievalQueryService retrievalQueryService,
                                 KnowledgeGraphPromptService knowledgeGraphPromptService,
                                 ChatClient.Builder chatClientBuilder) {
        this.knowledgeGraphVersionRepository = knowledgeGraphVersionRepository;
        this.courseAuthorizationService = courseAuthorizationService;
        this.chapterRepository = chapterRepository;
        this.knowledgePointRepository = knowledgePointRepository;
        this.knowledgePointEdgeRepository = knowledgePointEdgeRepository;
        this.retrievalQueryService = retrievalQueryService;
        this.knowledgeGraphPromptService = knowledgeGraphPromptService;
        this.chatClient = chatClientBuilder.build();
    }

    @Transactional
    public KnowledgeGraphVersionResponse generate(Long userId, Long courseId, GenerateKnowledgeGraphRequest request) {
        Course course = courseAuthorizationService.requireMemberCourse(userId, courseId);
        Chapter chapter = requireChapter(courseId, request.chapterId());
        List<KnowledgePoint> knowledgePoints = loadKnowledgePoints(courseId, chapter);
        List<KnowledgePointEdge> edges = loadEdges(courseId, knowledgePoints);
        String retrievalQuery = buildRetrievalQuery(course, chapter);
        List<RetrievalChunkResponse> contexts = retrievalQueryService.ragContext(
                userId,
                new RetrievalSearchRequest(retrievalQuery, courseId, null, normalizeTopK(request.topK()), null)
        );

        String content = chatClient.prompt()
                .system(knowledgeGraphPromptService.buildSystemPrompt())
                .user(knowledgeGraphPromptService.buildUserPrompt(
                        course,
                        chapter,
                        knowledgePoints,
                        edges,
                        retrievalQuery,
                        contexts
                ))
                .call()
                .content();
        if (!StringUtils.hasText(content)) {
            throw new AppException("INVALID_MODEL_RESPONSE", "graph", "Knowledge graph generation returned empty content");
        }
        ParsedGraphOutput parsed = parseOutput(content);

        KnowledgeGraphVersion version = new KnowledgeGraphVersion();
        version.setCourse(course);
        version.setChapter(chapter);
        version.setTitle(resolveTitle(course, chapter));
        version.setVersionNo(nextVersionNo(courseId, chapter));
        version.setSourceChunkCount(contexts.size());
        version.setGraphJson(parsed.graphJson());
        version.setMermaidMindmap(parsed.mermaidMindmap());
        version.setStatus(KnowledgeGraphStatus.ACTIVE);
        version = knowledgeGraphVersionRepository.save(version);
        return toResponse(version);
    }

    @Transactional(readOnly = true)
    public KnowledgeGraphVersionResponse getLatestGraph(Long userId, Long courseId, Long chapterId) {
        courseAuthorizationService.requireMemberCourse(userId, courseId);
        KnowledgeGraphVersion version = findLatest(courseId, chapterId);
        return toResponse(version);
    }

    @Transactional(readOnly = true)
    public MindmapResponse getLatestMindmap(Long userId, Long courseId, Long chapterId) {
        courseAuthorizationService.requireMemberCourse(userId, courseId);
        KnowledgeGraphVersion version = findLatest(courseId, chapterId);
        return new MindmapResponse(
                version.getCourse().getId(),
                version.getCourse().getTitle(),
                version.getChapter() != null ? version.getChapter().getId() : null,
                version.getChapter() != null ? version.getChapter().getTitle() : null,
                version.getTitle(),
                version.getVersionNo(),
                version.getMermaidMindmap(),
                version.getCreatedAt()
        );
    }

    private Chapter requireChapter(Long courseId, Long chapterId) {
        if (chapterId == null) {
            return null;
        }
        return chapterRepository.findByIdAndCourseId(chapterId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("graph", "Chapter not found in course: " + chapterId));
    }

    private List<KnowledgePoint> loadKnowledgePoints(Long courseId, Chapter chapter) {
        List<KnowledgePoint> all = knowledgePointRepository.findByCourseIdOrderBySortOrderAscIdAsc(courseId);
        if (chapter == null) {
            return all;
        }
        return all.stream()
                .filter(point -> point.getChapter() != null && point.getChapter().getId().equals(chapter.getId()))
                .toList();
    }

    private List<KnowledgePointEdge> loadEdges(Long courseId, List<KnowledgePoint> knowledgePoints) {
        Set<Long> ids = knowledgePoints.stream().map(KnowledgePoint::getId).collect(java.util.stream.Collectors.toSet());
        if (ids.isEmpty()) {
            return List.of();
        }
        return knowledgePointEdgeRepository.findByCourseIdOrderByIdAsc(courseId).stream()
                .filter(edge -> ids.contains(edge.getSourceKnowledgePoint().getId()) || ids.contains(edge.getTargetKnowledgePoint().getId()))
                .toList();
    }

    private String buildRetrievalQuery(Course course, Chapter chapter) {
        if (chapter != null) {
            return course.getTitle() + " " + chapter.getTitle() + " 知识图谱 思维导图 依赖关系 易混淆概念";
        }
        return course.getTitle() + " 课程总复习 知识图谱 思维导图 章节关系 核心知识点";
    }

    private int normalizeTopK(Integer topK) {
        return topK != null ? topK : DEFAULT_TOP_K;
    }

    private int nextVersionNo(Long courseId, Chapter chapter) {
        if (chapter == null) {
            return (int) knowledgeGraphVersionRepository.countByCourseIdAndChapterIdIsNull(courseId) + 1;
        }
        return (int) knowledgeGraphVersionRepository.countByCourseIdAndChapterId(courseId, chapter.getId()) + 1;
    }

    private KnowledgeGraphVersion findLatest(Long courseId, Long chapterId) {
        return (chapterId == null
                ? knowledgeGraphVersionRepository.findFirstByCourseIdAndChapterIdIsNullOrderByVersionNoDesc(courseId)
                : knowledgeGraphVersionRepository.findFirstByCourseIdAndChapterIdOrderByVersionNoDesc(courseId, chapterId))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "graph",
                        "Knowledge graph not found for course=" + courseId + ", chapter=" + chapterId
                ));
    }

    private String resolveTitle(Course course, Chapter chapter) {
        if (chapter == null) {
            return course.getTitle() + " 知识图谱";
        }
        return course.getTitle() + " - " + chapter.getTitle() + " 知识图谱";
    }

    private ParsedGraphOutput parseOutput(String content) {
        int graphJsonStart = content.indexOf(GRAPH_JSON_MARKER);
        int mermaidStart = content.indexOf(MERMAID_MARKER);
        if (graphJsonStart < 0 || mermaidStart < 0 || mermaidStart <= graphJsonStart) {
            throw new AppException("INVALID_MODEL_RESPONSE", "graph", "Graph output missing required markers");
        }
        String graphJson = content.substring(graphJsonStart + GRAPH_JSON_MARKER.length(), mermaidStart).trim();
        String mermaid = content.substring(mermaidStart + MERMAID_MARKER.length()).trim();
        if (!StringUtils.hasText(graphJson) || !StringUtils.hasText(mermaid)) {
            throw new AppException("INVALID_MODEL_RESPONSE", "graph", "Graph output sections cannot be empty");
        }
        return new ParsedGraphOutput(graphJson, mermaid);
    }

    private KnowledgeGraphVersionResponse toResponse(KnowledgeGraphVersion version) {
        return new KnowledgeGraphVersionResponse(
                version.getId(),
                version.getCourse().getId(),
                version.getCourse().getTitle(),
                version.getChapter() != null ? version.getChapter().getId() : null,
                version.getChapter() != null ? version.getChapter().getTitle() : null,
                version.getTitle(),
                version.getVersionNo(),
                version.getSourceChunkCount(),
                version.getGraphJson(),
                version.getMermaidMindmap(),
                version.getStatus().name(),
                version.getCreatedAt(),
                version.getUpdatedAt()
        );
    }

    private record ParsedGraphOutput(String graphJson, String mermaidMindmap) {
    }
}
