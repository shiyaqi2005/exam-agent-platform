package com.examagent.course.dto;

import com.examagent.course.entity.KnowledgePointStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateKnowledgePointRequest(
        Long chapterId,
        Long parentKnowledgePointId,

        @NotBlank
        @Size(max = 128)
        String name,

        @Size(max = 5000)
        String description,

        @NotNull
        @Min(1)
        @Max(5)
        Integer importance,

        @Min(0)
        Integer sortOrder,

        @NotNull
        KnowledgePointStatus status
) {
}
