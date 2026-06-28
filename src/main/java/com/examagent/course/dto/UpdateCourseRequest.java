package com.examagent.course.dto;

import com.examagent.course.entity.CourseStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateCourseRequest(
        @Size(max = 64)
        String courseCode,

        @NotBlank
        @Size(max = 128)
        String title,

        @Size(max = 5000)
        String description,

        @NotNull
        CourseStatus status
) {
}
