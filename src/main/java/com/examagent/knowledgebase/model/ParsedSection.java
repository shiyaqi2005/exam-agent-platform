package com.examagent.knowledgebase.model;

public record ParsedSection(
        int sequenceNo,
        Integer pageNo,
        Integer slideNo,
        String sectionTitle,
        String content
) {
}
