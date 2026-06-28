package com.examagent.course.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateChapterRequest(
        Long parentChapterId,

        @NotBlank
        @Size(max = 128)
        String title,

        @Size(max = 5000)
        String description,

        @Min(0)
        Integer sortOrder
) {
}
