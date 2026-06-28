package com.examagent.note.dto;

import jakarta.validation.constraints.Positive;

public record RegenerateKnowledgeNoteRequest(
        @Positive Integer topK
) {
}
