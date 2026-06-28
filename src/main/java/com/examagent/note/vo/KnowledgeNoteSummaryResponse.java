package com.examagent.note.vo;

import java.time.OffsetDateTime;

public record KnowledgeNoteSummaryResponse(
        Long id,
        Long courseId,
        Long chapterId,
        Long knowledgePointId,
        String title,
        Integer latestVersionNo,
        String status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
