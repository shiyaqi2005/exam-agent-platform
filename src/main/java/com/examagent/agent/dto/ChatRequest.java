package com.examagent.agent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @NotNull Long sessionId,
        @NotBlank @Size(max = 10000) String message,
        @Positive Integer topK
) {
}
