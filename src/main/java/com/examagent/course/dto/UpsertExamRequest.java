package com.examagent.course.dto;

import com.examagent.course.entity.ExamStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;

public record UpsertExamRequest(
        @NotBlank
        @Size(max = 128)
        String title,

        @NotNull
        OffsetDateTime examDate,

        @NotBlank
        @Size(max = 10000)
        String scopeDescription,

        @Size(max = 5000)
        String keyChapters,

        @Size(max = 5000)
        String questionTypeRequirements,

        @Size(max = 5000)
        String notes,

        @NotNull
        ExamStatus status
) {
}
