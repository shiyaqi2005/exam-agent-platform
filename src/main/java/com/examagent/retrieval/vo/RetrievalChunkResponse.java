package com.examagent.retrieval.vo;

import java.util.List;

public record RetrievalChunkResponse(
        String chunkId,
        Double score,
        Long fileId,
        String fileName,
        Long courseId,
        String contentType,
        String title,
        String chapterTitle,
        Integer pageNo,
        Integer slideNo,
        String content,
        String ocrText,
        String caption
) {
}
