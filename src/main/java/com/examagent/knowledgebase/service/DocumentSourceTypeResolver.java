package com.examagent.knowledgebase.service;

import com.examagent.common.exception.ConflictException;
import com.examagent.knowledgebase.entity.DocumentSourceType;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class DocumentSourceTypeResolver {

    public DocumentSourceType resolve(String fileName, String mediaType) {
        String normalized = fileName.toLowerCase(Locale.ROOT);
        if (normalized.endsWith(".pdf")) {
            return DocumentSourceType.PDF;
        }
        if (normalized.endsWith(".pptx")) {
            return DocumentSourceType.PPTX;
        }
        if (normalized.endsWith(".docx")) {
            return DocumentSourceType.DOCX;
        }
        if (normalized.endsWith(".md") || normalized.endsWith(".markdown")) {
            return DocumentSourceType.MARKDOWN;
        }
        if (mediaType != null && mediaType.startsWith("image/")) {
            return DocumentSourceType.IMAGE;
        }
        throw new ConflictException("knowledgebase", "Unsupported document type: " + fileName);
    }
}
