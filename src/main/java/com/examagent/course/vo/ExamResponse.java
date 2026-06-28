package com.examagent.course.vo;

import com.examagent.course.entity.ExamStatus;
import java.time.OffsetDateTime;

public record ExamResponse(
        Long id,
        Long courseId,
        String title,
        OffsetDateTime examDate,
        String scopeDescription,
        String keyChapters,
        String questionTypeRequirements,
        String notes,
        ExamStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
