package com.examagent.knowledgebase.vo;

public record DocumentChunkResponse(
        Long id,
        String chunkId,
        Long fileId,
        String fileName,
        Integer sequenceNo,
        String contentType,
        String title,
        String chapterTitle,
        Integer pageNo,
        Integer slideNo,
        String content,
        String ocrText,
        String caption,
        String indexStatus,
        String indexErrorMessage
) {
}
