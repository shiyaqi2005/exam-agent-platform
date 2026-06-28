package com.examagent.knowledgebase.vo;

public record DocumentTableResponse(
        Long id,
        Integer sequenceNo,
        Integer pageNo,
        Integer slideNo,
        String tableTitle,
        String markdownContent
) {
}
