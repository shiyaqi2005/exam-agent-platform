package com.examagent.note.vo;

import java.time.OffsetDateTime;
import java.util.List;

public record KnowledgeNoteVersionResponse(
        Long id,
        Long noteId,
        Integer versionNo,
        String retrievalQuery,
        Integer sourceChunkCount,
        String markdownContent,
        OffsetDateTime createdAt,
        List<NoteSourceChunkResponse> sources
) {
}
