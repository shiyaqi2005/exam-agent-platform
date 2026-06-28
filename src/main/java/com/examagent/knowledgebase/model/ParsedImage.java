package com.examagent.knowledgebase.model;

public record ParsedImage(
        int sequenceNo,
        Integer pageNo,
        Integer slideNo,
        String mediaType,
        byte[] content,
        Integer widthPx,
        Integer heightPx,
        String existingObjectKey,
        String existingBucket
) {
}
