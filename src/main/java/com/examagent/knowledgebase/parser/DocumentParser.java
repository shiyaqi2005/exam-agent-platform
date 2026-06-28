package com.examagent.knowledgebase.parser;

import com.examagent.knowledgebase.entity.CourseFile;
import com.examagent.knowledgebase.entity.DocumentSourceType;
import com.examagent.knowledgebase.model.ParsedDocument;
import java.io.IOException;
import java.nio.file.Path;

public interface DocumentParser {

    boolean supports(DocumentSourceType sourceType);

    String parserName();

    ParsedDocument parse(CourseFile courseFile, Path localFile) throws IOException;
}
