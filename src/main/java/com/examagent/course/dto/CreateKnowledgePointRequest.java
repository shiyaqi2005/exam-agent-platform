package com.examagent.course.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateKnowledgePointRequest(
        Long chapterId,
        Long parentKnowledgePointId,

        @NotBlank
        @Size(max = 128)
        String name,

        @Size(max = 5000)
        String description,

        @Min(1)
        @Max(5)
        Integer importance,

        @Min(0)
        Integer sortOrder
) {
}
