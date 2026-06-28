package com.examagent.knowledgebase.vo;

public record DocumentImageResponse(
        Long id,
        Integer sequenceNo,
        Integer pageNo,
        Integer slideNo,
        String mediaType,
        Integer widthPx,
        Integer heightPx,
        String analysisStatus,
        String ocrText,
        String caption,
        String errorMessage
) {
}
