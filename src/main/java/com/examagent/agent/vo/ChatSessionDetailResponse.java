package com.examagent.agent.vo;

import java.time.OffsetDateTime;
import java.util.List;

public record ChatSessionDetailResponse(
        Long id,
        Long courseId,
        String courseTitle,
        String title,
        String status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        List<ChatMessageResponse> messages
) {
}
