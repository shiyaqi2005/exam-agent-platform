package com.examagent.course.dto;

import com.examagent.course.entity.ChapterStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateChapterRequest(
        Long parentChapterId,

        @NotBlank
        @Size(max = 128)
        String title,

        @Size(max = 5000)
        String description,

        @Min(0)
        Integer sortOrder,

        @NotNull
        ChapterStatus status
) {
}
