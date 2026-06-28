package com.examagent.user.vo;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record StudyProfileResponse(
        Long id,
        Long courseId,
        String courseTitle,
        String courseCode,
        Long ownerUserId,
        String currentStage,
        String status,
        BigDecimal overallProgress,
        OffsetDateTime lastStudiedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
