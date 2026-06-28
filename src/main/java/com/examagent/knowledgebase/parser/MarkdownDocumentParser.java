package com.examagent.knowledgebase.parser;

import com.examagent.knowledgebase.entity.CourseFile;
import com.examagent.knowledgebase.entity.DocumentSourceType;
import com.examagent.knowledgebase.model.ParsedDocument;
import com.examagent.knowledgebase.model.ParsedSection;
import com.examagent.knowledgebase.model.ParsedTable;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class MarkdownDocumentParser implements DocumentParser {

    @Override
    public boolean supports(DocumentSourceType sourceType) {
        return sourceType == DocumentSourceType.MARKDOWN;
    }

    @Override
    public String parserName() {
        return "markdown-document-parser";
    }

    @Override
    public ParsedDocument parse(CourseFile courseFile, Path localFile) throws IOException {
        List<String> lines = Files.readAllLines(localFile, StandardCharsets.UTF_8);
        ParsedDocument.Builder builder = ParsedDocument.builder();

        int sectionSequence = 1;
        String currentTitle = "Document";
        StringBuilder currentContent = new StringBuilder();
        for (String line : lines) {
            if (line.startsWith("#")) {
                if (currentContent.length() > 0) {
                    builder.addSection(new ParsedSection(sectionSequence++, null, null, currentTitle, currentContent.toString().trim()));
                    currentContent = new StringBuilder();
                }
                currentTitle = line.replaceFirst("^#+\\s*", "").trim();
                continue;
            }
            currentContent.append(line).append(System.lineSeparator());
        }
        if (currentContent.length() > 0) {
            builder.addSection(new ParsedSection(sectionSequence, null, null, currentTitle, currentContent.toString().trim()));
        }

        extractMarkdownTables(lines).forEach(builder::addTable);
        return builder.build();
    }

    private List<ParsedTable> extractMarkdownTables(List<String> lines) {
        List<ParsedTable> tables = new ArrayList<>();
        List<String> currentTable = new ArrayList<>();
        int sequence = 1;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.contains("|")) {
                currentTable.add(line);
                continue;
            }
            if (!currentTable.isEmpty()) {
                if (currentTable.size() >= 2 && currentTable.get(1).matches("\\s*\\|?\\s*[:\\-\\| ]+\\s*\\|?\\s*")) {
                    int currentSequence = sequence++;
                    tables.add(new ParsedTable(currentSequence, null, null, "Markdown Table " + currentSequence, String.join(System.lineSeparator(), currentTable)));
                }
                currentTable = new ArrayList<>();
            }
        }
        if (!currentTable.isEmpty() && currentTable.size() >= 2
                && currentTable.get(1).matches("\\s*\\|?\\s*[:\\-\\| ]+\\s*\\|?\\s*")) {
            tables.add(new ParsedTable(sequence, null, null, "Markdown Table " + sequence, String.join(System.lineSeparator(), currentTable)));
        }
        return tables;
    }
}
