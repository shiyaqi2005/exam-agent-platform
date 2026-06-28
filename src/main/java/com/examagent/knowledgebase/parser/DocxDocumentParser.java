package com.examagent.knowledgebase.parser;

import com.examagent.knowledgebase.entity.CourseFile;
import com.examagent.knowledgebase.entity.DocumentSourceType;
import com.examagent.knowledgebase.model.ParsedDocument;
import com.examagent.knowledgebase.model.ParsedImage;
import com.examagent.knowledgebase.model.ParsedSection;
import com.examagent.knowledgebase.model.ParsedTable;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.stereotype.Component;

@Component
public class DocxDocumentParser implements DocumentParser {

    @Override
    public boolean supports(DocumentSourceType sourceType) {
        return sourceType == DocumentSourceType.DOCX;
    }

    @Override
    public String parserName() {
        return "docx-document-parser";
    }

    @Override
    public ParsedDocument parse(CourseFile courseFile, Path localFile) throws IOException {
        ParsedDocument.Builder builder = ParsedDocument.builder();
        try (var inputStream = Files.newInputStream(localFile);
             XWPFDocument document = new XWPFDocument(inputStream)) {
            int sectionSequence = 1;
            String currentTitle = "Document";
            StringBuilder currentContent = new StringBuilder();
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                String text = paragraph.getText();
                if (text == null || text.isBlank()) {
                    continue;
                }
                if (isHeading(paragraph)) {
                    if (currentContent.length() > 0) {
                        builder.addSection(new ParsedSection(sectionSequence++, null, null, currentTitle, currentContent.toString().trim()));
                        currentContent = new StringBuilder();
                    }
                    currentTitle = text.trim();
                } else {
                    currentContent.append(text).append(System.lineSeparator());
                }
            }
            if (currentContent.length() > 0) {
                builder.addSection(new ParsedSection(sectionSequence, null, null, currentTitle, currentContent.toString().trim()));
            }

            int tableSequence = 1;
            for (XWPFTable table : document.getTables()) {
                int currentSequence = tableSequence++;
                builder.addTable(new ParsedTable(currentSequence, null, null, "Word Table " + currentSequence, toMarkdown(table)));
            }

            int imageSequence = 1;
            for (var pictureData : document.getAllPictures()) {
                builder.addImage(new ParsedImage(
                        imageSequence++,
                        null,
                        null,
                        pictureData.getPackagePart().getContentType(),
                        pictureData.getData(),
                        null,
                        null,
                        null,
                        null
                ));
            }
        }
        return builder.build();
    }

    private boolean isHeading(XWPFParagraph paragraph) {
        String style = paragraph.getStyle();
        return style != null && style.toLowerCase().startsWith("heading");
    }

    private String toMarkdown(XWPFTable table) {
        List<List<String>> rows = new ArrayList<>();
        for (XWPFTableRow row : table.getRows()) {
            List<String> values = new ArrayList<>();
            for (XWPFTableCell cell : row.getTableCells()) {
                values.add(cell.getText());
            }
            rows.add(values);
        }
        if (rows.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        builder.append("|");
        rows.get(0).forEach(cell -> builder.append(" ").append(cell).append(" |"));
        builder.append(System.lineSeparator()).append("|");
        rows.get(0).forEach(cell -> builder.append(" --- |"));
        for (int index = 1; index < rows.size(); index++) {
            builder.append(System.lineSeparator()).append("|");
            rows.get(index).forEach(cell -> builder.append(" ").append(cell).append(" |"));
        }
        return builder.toString();
    }
}
