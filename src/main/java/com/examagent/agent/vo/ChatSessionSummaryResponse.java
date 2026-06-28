package com.examagent.agent.vo;

import java.time.OffsetDateTime;

public record ChatSessionSummaryResponse(
        Long id,
        Long courseId,
        String courseTitle,
        String title,
        String status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
