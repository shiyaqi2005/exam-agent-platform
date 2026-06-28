package com.examagent.knowledgebase.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.knowledge.processing")
public record DocumentProcessingProperties(
        @NotBlank String tempDir
) {
}
