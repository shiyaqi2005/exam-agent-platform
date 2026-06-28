package com.examagent.knowledgebase.parser;

import com.examagent.knowledgebase.entity.CourseFile;
import com.examagent.knowledgebase.entity.DocumentSourceType;
import com.examagent.knowledgebase.model.ParsedDocument;
import com.examagent.knowledgebase.model.ParsedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.springframework.stereotype.Component;

@Component
public class ImageDocumentParser implements DocumentParser {

    @Override
    public boolean supports(DocumentSourceType sourceType) {
        return sourceType == DocumentSourceType.IMAGE;
    }

    @Override
    public String parserName() {
        return "image-document-parser";
    }

    @Override
    public ParsedDocument parse(CourseFile courseFile, Path localFile) throws IOException {
        var bufferedImage = ImageIO.read(localFile.toFile());
        if (bufferedImage == null) {
            throw new IOException("Unable to decode image document: " + localFile.getFileName());
        }
        return ParsedDocument.builder()
                .addImage(new ParsedImage(
                        1,
                        null,
                        null,
                        courseFile.getMediaType(),
                        null,
                        bufferedImage.getWidth(),
                        bufferedImage.getHeight(),
                        courseFile.getStoredObjectKey(),
                        courseFile.getStorageBucket()
                ))
                .addWarning("Image document requires OCR and caption analysis for full parsing.")
                .build();
    }
}
