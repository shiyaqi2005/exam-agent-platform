package com.examagent.note.vo;

public record NoteSourceChunkResponse(
        String chunkId,
        Double score,
        Long fileId,
        String fileName,
        String chapterTitle,
        Integer pageNo,
        Integer slideNo,
        String content
) {
}
