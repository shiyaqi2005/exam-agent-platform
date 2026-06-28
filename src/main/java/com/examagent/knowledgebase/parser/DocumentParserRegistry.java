package com.examagent.knowledgebase.parser;

import com.examagent.common.exception.ResourceNotFoundException;
import com.examagent.knowledgebase.entity.DocumentSourceType;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class DocumentParserRegistry {

    private final List<DocumentParser> parsers;

    public DocumentParserRegistry(List<DocumentParser> parsers) {
        this.parsers = parsers;
    }

    public DocumentParser getParser(DocumentSourceType sourceType) {
        return parsers.stream()
                .filter(parser -> parser.supports(sourceType))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "knowledgebase",
                        "No parser registered for source type: " + sourceType
                ));
    }
}
