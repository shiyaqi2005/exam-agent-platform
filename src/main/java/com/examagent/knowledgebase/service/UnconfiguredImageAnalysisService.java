package com.examagent.knowledgebase.service;

import com.examagent.common.exception.ServiceUnavailableException;
import com.examagent.knowledgebase.model.ImageAnalysisResult;
import java.nio.file.Path;
import org.springframework.stereotype.Service;

@Service
public class UnconfiguredImageAnalysisService implements ImageAnalysisService {

    @Override
    public ImageAnalysisResult analyze(Path imageFile, String mediaType) {
        throw new ServiceUnavailableException(
                "knowledgebase",
                "Image OCR/caption integration is not configured for media type: " + mediaType
        );
    }
}
