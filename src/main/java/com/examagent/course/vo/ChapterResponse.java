package com.examagent.course.vo;

import com.examagent.course.entity.ChapterStatus;
import java.time.OffsetDateTime;

public record ChapterResponse(
        Long id,
        Long courseId,
        Long parentChapterId,
        String title,
        String description,
        Integer sortOrder,
        ChapterStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
