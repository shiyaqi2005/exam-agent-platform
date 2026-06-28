package com.examagent.note.vo;

import java.time.OffsetDateTime;

public record KnowledgeNoteDetailResponse(
        Long id,
        Long courseId,
        String courseTitle,
        Long chapterId,
        String chapterTitle,
        Long knowledgePointId,
        String knowledgePointName,
        String title,
        Integer latestVersionNo,
        String status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        KnowledgeNoteVersionResponse latestVersion
) {
}
