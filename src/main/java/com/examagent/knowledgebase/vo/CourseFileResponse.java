package com.examagent.knowledgebase.vo;

import com.examagent.knowledgebase.entity.CourseFileStatus;
import com.examagent.knowledgebase.entity.DocumentSourceType;
import java.time.OffsetDateTime;

public record CourseFileResponse(
        Long id,
        Long courseId,
        Long uploadedByUserId,
        String originalFileName,
        String mediaType,
        Long fileSize,
        DocumentSourceType sourceType,
        CourseFileStatus status,
        Long latestParseTaskId,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
