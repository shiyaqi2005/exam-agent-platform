package com.examagent.graph.vo;

import java.time.OffsetDateTime;

public record MindmapResponse(
        Long courseId,
        String courseTitle,
        Long chapterId,
        String chapterTitle,
        String title,
        Integer versionNo,
        String mermaidMindmap,
        OffsetDateTime createdAt
) {
}
