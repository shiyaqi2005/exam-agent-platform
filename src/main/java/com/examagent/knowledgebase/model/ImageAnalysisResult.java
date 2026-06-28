package com.examagent.knowledgebase.model;

public record ImageAnalysisResult(
        String ocrText,
        String caption
) {
}
