package com.examagent.course.vo;

import com.examagent.course.entity.KnowledgePointStatus;
import java.time.OffsetDateTime;

public record KnowledgePointResponse(
        Long id,
        Long courseId,
        Long chapterId,
        Long parentKnowledgePointId,
        String name,
        String description,
        Integer importance,
        Integer sortOrder,
        KnowledgePointStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
