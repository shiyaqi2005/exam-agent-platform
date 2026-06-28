package com.examagent.retrieval.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.retrieval.service")
public record RetrievalServiceProperties(
        @NotBlank String baseUrl,
        @Min(1) int topK,
        @Min(100) int timeoutMillis
) {
}
