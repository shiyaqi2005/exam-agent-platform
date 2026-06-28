package com.examagent.knowledgebase.model;

public record ParsedTable(
        int sequenceNo,
        Integer pageNo,
        Integer slideNo,
        String tableTitle,
        String markdownContent
) {
}
