package com.examagent.knowledgebase.vo;

import java.time.OffsetDateTime;

public record RetrievalIndexSyncLogResponse(
        Long id,
        Long fileId,
        String status,
        Integer chunkCount,
        String errorMessage,
        OffsetDateTime startedAt,
        OffsetDateTime finishedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
