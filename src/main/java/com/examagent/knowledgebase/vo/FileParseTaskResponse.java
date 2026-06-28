package com.examagent.knowledgebase.vo;

import com.examagent.knowledgebase.entity.ParseTaskStatus;
import java.time.OffsetDateTime;

public record FileParseTaskResponse(
        Long id,
        Long fileId,
        ParseTaskStatus status,
        String parserName,
        String errorMessage,
        String warningMessage,
        OffsetDateTime startedAt,
        OffsetDateTime finishedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
