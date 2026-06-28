package com.examagent.retrieval.service;

import com.examagent.course.service.CourseAuthorizationService;
import com.examagent.knowledgebase.repository.CourseFileRepository;
import com.examagent.knowledgebase.entity.DocumentChunk;
import com.examagent.knowledgebase.repository.DocumentChunkRepository;
import com.examagent.retrieval.client.RetrievalServiceClient;
import com.examagent.retrieval.config.RetrievalServiceProperties;
import com.examagent.retrieval.dto.RetrievalSearchRequest;
import com.examagent.retrieval.vo.RetrievalChunkResponse;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.springframework.stereotype.Service;

@Service
public class RetrievalQueryService {

    private final CourseAuthorizationService courseAuthorizationService;
    private final RetrievalServiceClient retrievalServiceClient;
    private final RetrievalServiceProperties retrievalServiceProperties;
    private final DocumentChunkRepository documentChunkRepository;
    private final CourseFileRepository courseFileRepository;
    private final RetrievalRerankService retrievalRerankService;

    public RetrievalQueryService(CourseAuthorizationService courseAuthorizationService,
                                 RetrievalServiceClient retrievalServiceClient,
                                 RetrievalServiceProperties retrievalServiceProperties,
                                 DocumentChunkRepository documentChunkRepository,
                                 CourseFileRepository courseFileRepository,
                                 RetrievalRerankService retrievalRerankService) {
        this.courseAuthorizationService = courseAuthorizationService;
        this.retrievalServiceClient = retrievalServiceClient;
        this.retrievalServiceProperties = retrievalServiceProperties;
        this.documentChunkRepository = documentChunkRepository;
        this.courseFileRepository = courseFileRepository;
        this.retrievalRerankService = retrievalRerankService;
    }

    public List<RetrievalChunkResponse> search(Long userId, RetrievalSearchRequest request) {
        if (request.courseId() != null) {
            courseAuthorizationService.requireMemberCourse(userId, request.courseId());
        }
        if (request.fileId() != null) {
            var file = courseFileRepository.findById(request.fileId())
                    .orElseThrow(() -> new com.examagent.common.exception.ResourceNotFoundException(
                            "knowledgebase",
                            "Course file not found: " + request.fileId()
                    ));
            courseAuthorizationService.requireMemberCourse(userId, file.getCourse().getId());
        }
        RetrievalServiceClient.SearchResponse response = retrievalServiceClient.search(
                new RetrievalServiceClient.SearchRequest(
                        request.query(),
                        request.topK() != null ? request.topK() : retrievalServiceProperties.topK(),
                        userId,
                        request.courseId(),
                        request.fileId(),
                        request.contentTypes()
                )
        );
        List<String> chunkIds = response.hits().stream().map(RetrievalServiceClient.SearchHit::chunkId).toList();
        Map<String, DocumentChunk> chunkMap = documentChunkRepository.findByChunkIdIn(chunkIds)
                .stream()
                .collect(java.util.stream.Collectors.toMap(DocumentChunk::getChunkId, Function.identity()));

        List<RetrievalChunkResponse> chunks = response.hits().stream()
                .map(hit -> toResponse(chunkMap.get(hit.chunkId()), hit.score()))
                .filter(java.util.Objects::nonNull)
                .toList();
        return retrievalRerankService.rerank(request.query(), chunks);
    }

    public List<RetrievalChunkResponse> ragContext(Long userId, RetrievalSearchRequest request) {
        return search(userId, request);
    }

    private RetrievalChunkResponse toResponse(DocumentChunk chunk, Double score) {
        if (chunk == null) {
            return null;
        }
        return new RetrievalChunkResponse(
                chunk.getChunkId(),
                score,
                chunk.getFile().getId(),
                chunk.getFile().getOriginalFileName(),
                chunk.getCourse().getId(),
                chunk.getContentType().name(),
                chunk.getTitle(),
                chunk.getChapterTitle(),
                chunk.getPageNo(),
                chunk.getSlideNo(),
                chunk.getContent(),
                chunk.getOcrText(),
                chunk.getCaption()
        );
    }
}
