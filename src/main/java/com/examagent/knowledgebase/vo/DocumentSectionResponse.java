package com.examagent.knowledgebase.vo;

public record DocumentSectionResponse(
        Long id,
        Integer sequenceNo,
        Integer pageNo,
        Integer slideNo,
        String sectionTitle,
        String content
) {
}
