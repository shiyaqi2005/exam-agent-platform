package com.examagent.retrieval.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record RetrievalSearchRequest(
        @NotBlank String query,
        Long courseId,
        Long fileId,
        @Min(1) Integer topK,
        List<String> contentTypes
) {
}
