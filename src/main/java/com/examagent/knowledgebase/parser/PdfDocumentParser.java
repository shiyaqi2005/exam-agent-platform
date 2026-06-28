package com.examagent.knowledgebase.parser;

import com.examagent.knowledgebase.entity.CourseFile;
import com.examagent.knowledgebase.entity.DocumentSourceType;
import com.examagent.knowledgebase.model.ParsedDocument;
import com.examagent.knowledgebase.model.ParsedImage;
import com.examagent.knowledgebase.model.ParsedSection;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.graphics.PDXObject;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

@Component
public class PdfDocumentParser implements DocumentParser {

    @Override
    public boolean supports(DocumentSourceType sourceType) {
        return sourceType == DocumentSourceType.PDF;
    }

    @Override
    public String parserName() {
        return "pdf-document-parser";
    }

    @Override
    public ParsedDocument parse(CourseFile courseFile, Path localFile) throws IOException {
        ParsedDocument.Builder builder = ParsedDocument.builder();
        try (PDDocument document = Loader.loadPDF(localFile.toFile())) {
            PDFTextStripper stripper = new PDFTextStripper();
            int imageSequence = 1;
            for (int pageIndex = 0; pageIndex < document.getNumberOfPages(); pageIndex++) {
                int pageNo = pageIndex + 1;
                stripper.setStartPage(pageNo);
                stripper.setEndPage(pageNo);
                String pageText = stripper.getText(document).trim();
                if (!pageText.isBlank()) {
                    builder.addSection(new ParsedSection(pageNo, pageNo, null, "Page " + pageNo, pageText));
                }

                PDPage page = document.getPage(pageIndex);
                PDResources resources = page.getResources();
                if (resources == null) {
                    continue;
                }
                for (var name : resources.getXObjectNames()) {
                    PDXObject xObject = resources.getXObject(name);
                    if (xObject instanceof PDImageXObject imageXObject) {
                        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                        ImageIO.write(imageXObject.getImage(), "png", outputStream);
                        builder.addImage(new ParsedImage(
                                imageSequence++,
                                pageNo,
                                null,
                                "image/png",
                                outputStream.toByteArray(),
                                imageXObject.getWidth(),
                                imageXObject.getHeight(),
                                null,
                                null
                        ));
                    }
                }
            }
        }
        return builder.build();
    }
}
