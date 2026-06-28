package com.examagent.knowledgebase.service;

import com.examagent.common.exception.ResourceNotFoundException;
import com.examagent.course.service.CourseAuthorizationService;
import com.examagent.knowledgebase.repository.CourseFileRepository;
import com.examagent.knowledgebase.repository.DocumentChunkRepository;
import com.examagent.knowledgebase.repository.DocumentImageRepository;
import com.examagent.knowledgebase.repository.DocumentSectionRepository;
import com.examagent.knowledgebase.repository.DocumentTableRepository;
import com.examagent.knowledgebase.vo.DocumentImageResponse;
import com.examagent.knowledgebase.vo.DocumentChunkResponse;
import com.examagent.knowledgebase.vo.DocumentSectionResponse;
import com.examagent.knowledgebase.vo.DocumentTableResponse;
import com.examagent.knowledgebase.vo.RetrievalIndexSyncLogResponse;
import com.examagent.knowledgebase.repository.RetrievalIndexSyncLogRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DocumentParseQueryService {

    private final CourseFileRepository courseFileRepository;
    private final CourseAuthorizationService courseAuthorizationService;
    private final DocumentSectionRepository documentSectionRepository;
    private final DocumentImageRepository documentImageRepository;
    private final DocumentTableRepository documentTableRepository;
    private final DocumentChunkRepository documentChunkRepository;
    private final RetrievalIndexSyncLogRepository retrievalIndexSyncLogRepository;

    public DocumentParseQueryService(CourseFileRepository courseFileRepository,
                                     CourseAuthorizationService courseAuthorizationService,
                                     DocumentSectionRepository documentSectionRepository,
                                     DocumentImageRepository documentImageRepository,
                                     DocumentTableRepository documentTableRepository,
                                     DocumentChunkRepository documentChunkRepository,
                                     RetrievalIndexSyncLogRepository retrievalIndexSyncLogRepository) {
        this.courseFileRepository = courseFileRepository;
        this.courseAuthorizationService = courseAuthorizationService;
        this.documentSectionRepository = documentSectionRepository;
        this.documentImageRepository = documentImageRepository;
        this.documentTableRepository = documentTableRepository;
        this.documentChunkRepository = documentChunkRepository;
        this.retrievalIndexSyncLogRepository = retrievalIndexSyncLogRepository;
    }

    public List<DocumentSectionResponse> listSections(Long userId, Long fileId) {
        validateAccess(userId, fileId);
        return documentSectionRepository.findByFileIdOrderBySequenceNoAsc(fileId)
                .stream()
                .map(section -> new DocumentSectionResponse(
                        section.getId(),
                        section.getSequenceNo(),
                        section.getPageNo(),
                        section.getSlideNo(),
                        section.getSectionTitle(),
                        section.getContent()
                ))
                .toList();
    }

    public List<DocumentImageResponse> listImages(Long userId, Long fileId) {
        validateAccess(userId, fileId);
        return documentImageRepository.findByFileIdOrderBySequenceNoAsc(fileId)
                .stream()
                .map(image -> new DocumentImageResponse(
                        image.getId(),
                        image.getSequenceNo(),
                        image.getPageNo(),
                        image.getSlideNo(),
                        image.getMediaType(),
                        image.getWidthPx(),
                        image.getHeightPx(),
                        image.getAnalysisStatus().name(),
                        image.getOcrText(),
                        image.getCaption(),
                        image.getErrorMessage()
                ))
                .toList();
    }

    public List<DocumentTableResponse> listTables(Long userId, Long fileId) {
        validateAccess(userId, fileId);
        return documentTableRepository.findByFileIdOrderBySequenceNoAsc(fileId)
                .stream()
                .map(table -> new DocumentTableResponse(
                        table.getId(),
                        table.getSequenceNo(),
                        table.getPageNo(),
                        table.getSlideNo(),
                        table.getTableTitle(),
                        table.getMarkdownContent()
                ))
                .toList();
    }

    public List<DocumentChunkResponse> listChunks(Long userId, Long courseId) {
        courseAuthorizationService.requireMemberCourse(userId, courseId);
        return documentChunkRepository.findByCourseIdOrderBySequenceNoAsc(courseId)
                .stream()
                .map(chunk -> new DocumentChunkResponse(
                        chunk.getId(),
                        chunk.getChunkId(),
                        chunk.getFile().getId(),
                        chunk.getFile().getOriginalFileName(),
                        chunk.getSequenceNo(),
                        chunk.getContentType().name(),
                        chunk.getTitle(),
                        chunk.getChapterTitle(),
                        chunk.getPageNo(),
                        chunk.getSlideNo(),
                        chunk.getContent(),
                        chunk.getOcrText(),
                        chunk.getCaption(),
                        chunk.getIndexStatus().name(),
                        chunk.getIndexErrorMessage()
                ))
                .toList();
    }

    public RetrievalIndexSyncLogResponse getLatestSyncLog(Long userId, Long fileId) {
        validateAccess(userId, fileId);
        var log = retrievalIndexSyncLogRepository.findTopByFileIdOrderByCreatedAtDesc(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("retrieval", "Retrieval sync log not found for file: " + fileId));
        return new RetrievalIndexSyncLogResponse(
                log.getId(),
                log.getFile().getId(),
                log.getStatus().name(),
                log.getChunkCount(),
                log.getErrorMessage(),
                log.getStartedAt(),
                log.getFinishedAt(),
                log.getCreatedAt(),
                log.getUpdatedAt()
        );
    }

    private void validateAccess(Long userId, Long fileId) {
        var courseFile = courseFileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("knowledgebase", "Course file not found: " + fileId));
        courseAuthorizationService.requireMemberCourse(userId, courseFile.getCourse().getId());
    }
}
