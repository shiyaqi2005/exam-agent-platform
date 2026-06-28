package com.examagent.course.vo;

import com.examagent.course.entity.CourseStatus;
import java.time.OffsetDateTime;

public record CourseResponse(
        Long id,
        String courseCode,
        String title,
        String description,
        CourseStatus status,
        Long ownerUserId,
        String ownerDisplayName,
        String membershipRole,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
