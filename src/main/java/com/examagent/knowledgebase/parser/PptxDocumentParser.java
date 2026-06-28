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
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFPictureShape;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFTable;
import org.apache.poi.xslf.usermodel.XSLFTableRow;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import org.springframework.stereotype.Component;

@Component
public class PptxDocumentParser implements DocumentParser {

    @Override
    public boolean supports(DocumentSourceType sourceType) {
        return sourceType == DocumentSourceType.PPTX;
    }

    @Override
    public String parserName() {
        return "pptx-document-parser";
    }

    @Override
    public ParsedDocument parse(CourseFile courseFile, Path localFile) throws IOException {
        ParsedDocument.Builder builder = ParsedDocument.builder();
        try (var inputStream = Files.newInputStream(localFile);
             XMLSlideShow slideShow = new XMLSlideShow(inputStream)) {
            int imageSequence = 1;
            int tableSequence = 1;
            for (int slideIndex = 0; slideIndex < slideShow.getSlides().size(); slideIndex++) {
                int slideNo = slideIndex + 1;
                var slide = slideShow.getSlides().get(slideIndex);
                String title = slide.getTitle() != null ? slide.getTitle() : "Slide " + slideNo;
                StringBuilder slideText = new StringBuilder();
                for (XSLFShape shape : slide.getShapes()) {
                    if (shape instanceof XSLFTextShape textShape) {
                        String text = textShape.getText();
                        if (text != null && !text.isBlank()) {
                            slideText.append(text).append(System.lineSeparator());
                        }
                    }
                    if (shape instanceof XSLFTable table) {
                        builder.addTable(new ParsedTable(
                                tableSequence++,
                                null,
                                slideNo,
                                title + " Table",
                                toMarkdown(table)
                        ));
                    }
                    if (shape instanceof XSLFPictureShape pictureShape) {
                        var pictureData = pictureShape.getPictureData();
                        builder.addImage(new ParsedImage(
                                imageSequence++,
                                null,
                                slideNo,
                                pictureData.getMimeType(),
                                pictureData.getData(),
                                (int) pictureShape.getAnchor().getWidth(),
                                (int) pictureShape.getAnchor().getHeight(),
                                null,
                                null
                        ));
                    }
                }
                if (slideText.length() > 0) {
                    builder.addSection(new ParsedSection(slideNo, null, slideNo, title, slideText.toString().trim()));
                }
            }
        }
        return builder.build();
    }

    private String toMarkdown(XSLFTable table) {
        StringBuilder builder = new StringBuilder();
        boolean headerWritten = false;
        for (XSLFTableRow row : table.getRows()) {
            builder.append("|");
            row.getCells().forEach(cell -> builder.append(" ").append(cell.getText()).append(" |"));
            builder.append(System.lineSeparator());
            if (!headerWritten) {
                builder.append("|");
                row.getCells().forEach(cell -> builder.append(" --- |"));
                builder.append(System.lineSeparator());
                headerWritten = true;
            }
        }
        return builder.toString().trim();
    }
}
