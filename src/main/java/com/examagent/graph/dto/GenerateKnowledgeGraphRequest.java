package com.examagent.graph.dto;

import jakarta.validation.constraints.Positive;

public record GenerateKnowledgeGraphRequest(
        Long chapterId,
        @Positive Integer topK
) {
}
