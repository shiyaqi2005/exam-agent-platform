package com.examagent.agent.vo;

public record ChatSourceResponse(
        String chunkId,
        Double score,
        Long fileId,
        String fileName,
        Long courseId,
        String contentType,
        String title,
        String chapterTitle,
        Integer pageNo,
        Integer slideNo,
        String content
) {
}
