package com.examagent.graph.vo;

import java.time.OffsetDateTime;

public record KnowledgeGraphVersionResponse(
        Long id,
        Long courseId,
        String courseTitle,
        Long chapterId,
        String chapterTitle,
        String title,
        Integer versionNo,
        Integer sourceChunkCount,
        String graphJson,
        String mermaidMindmap,
        String status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
