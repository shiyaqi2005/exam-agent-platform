package com.examagent.retrieval.service;

import com.examagent.knowledgebase.entity.CourseFile;
import com.examagent.knowledgebase.entity.DocumentChunk;
import com.examagent.knowledgebase.entity.RetrievalIndexSyncLog;
import com.examagent.knowledgebase.entity.RetrievalSyncStatus;
import com.examagent.knowledgebase.repository.RetrievalIndexSyncLogRepository;
import com.examagent.retrieval.client.RetrievalServiceClient;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RetrievalIndexSyncService {

    private final RetrievalServiceClient retrievalServiceClient;
    private final RetrievalIndexSyncLogRepository syncLogRepository;

    public RetrievalIndexSyncService(RetrievalServiceClient retrievalServiceClient,
                                     RetrievalIndexSyncLogRepository syncLogRepository) {
        this.retrievalServiceClient = retrievalServiceClient;
        this.syncLogRepository = syncLogRepository;
    }

    public RetrievalIndexSyncLog syncFileChunks(CourseFile courseFile, List<DocumentChunk> chunks) {
        RetrievalIndexSyncLog log = new RetrievalIndexSyncLog();
        log.setFile(courseFile);
        log.setStatus(RetrievalSyncStatus.PENDING);
        log.setChunkCount(chunks.size());
        log.setStartedAt(OffsetDateTime.now());
        syncLogRepository.save(log);

        try {
            retrievalServiceClient.replaceFileChunks(new RetrievalServiceClient.ReplaceFileChunksRequest(
                    courseFile.getId(),
                    chunks.stream().map(this::toPayload).toList()
            ));
            log.setStatus(RetrievalSyncStatus.SUCCEEDED);
            log.setFinishedAt(OffsetDateTime.now());
            return syncLogRepository.save(log);
        } catch (RuntimeException exception) {
            log.setStatus(RetrievalSyncStatus.FAILED);
            log.setErrorMessage(exception.getMessage());
            log.setFinishedAt(OffsetDateTime.now());
            syncLogRepository.save(log);
            throw exception;
        }
    }

    private RetrievalServiceClient.ChunkPayload toPayload(DocumentChunk chunk) {
        return new RetrievalServiceClient.ChunkPayload(
                chunk.getChunkId(),
                chunk.getUser().getId(),
                chunk.getCourse().getId(),
                chunk.getFile().getId(),
                chunk.getChapter() != null ? chunk.getChapter().getId() : null,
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
