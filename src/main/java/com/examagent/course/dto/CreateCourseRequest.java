package com.examagent.course.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCourseRequest(
        @Size(max = 64)
        String courseCode,

        @NotBlank
        @Size(max = 128)
        String title,

        @Size(max = 5000)
        String description
) {
}
