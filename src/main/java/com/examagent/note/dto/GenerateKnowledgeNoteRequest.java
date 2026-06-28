package com.examagent.note.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record GenerateKnowledgeNoteRequest(
        Long chapterId,
        Long knowledgePointId,
        @Size(max = 255) String title,
        @Positive Integer topK
) {
}
