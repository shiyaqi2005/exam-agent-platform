package com.examagent.knowledgebase.service;

import com.examagent.knowledgebase.model.ImageAnalysisResult;
import java.nio.file.Path;

public interface ImageAnalysisService {

    ImageAnalysisResult analyze(Path imageFile, String mediaType);
}
