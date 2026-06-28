package com.examagent.knowledgebase.service;

import com.examagent.common.exception.ResourceNotFoundException;
import com.examagent.course.service.CourseAuthorizationService;
import com.examagent.knowledgebase.repository.CourseFileRepository;
import com.examagent.knowledgebase.repository.DocumentImageRepository;
import com.examagent.knowledgebase.repository.DocumentSectionRepository;
import com.examagent.knowledgebase.repository.DocumentTableRepository;
import com.examagent.knowledgebase.vo.DocumentImageResponse;
import com.examagent.knowledgebase.vo.DocumentSectionResponse;
import com.examagent.knowledgebase.vo.DocumentTableResponse;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DocumentParseQueryService {

    private final CourseFileRepository courseFileRepository;
    private final CourseAuthorizationService courseAuthorizationService;
    private final DocumentSectionRepository documentSectionRepository;
    private final DocumentImageRepository documentImageRepository;
    private final DocumentTableRepository documentTableRepository;

    public DocumentParseQueryService(CourseFileRepository courseFileRepository,
                                     CourseAuthorizationService courseAuthorizationService,
                                     DocumentSectionRepository documentSectionRepository,
                                     DocumentImageRepository documentImageRepository,
                                     DocumentTableRepository documentTableRepository) {
        this.courseFileRepository = courseFileRepository;
        this.courseAuthorizationService = courseAuthorizationService;
        this.documentSectionRepository = documentSectionRepository;
        this.documentImageRepository = documentImageRepository;
        this.documentTableRepository = documentTableRepository;
    }

    public List<DocumentSectionResponse> listSections(Long userId, Long fileId) {
        validateAccess(userId, fileId);
        return documentSectionRepository.findByFileIdOrderBySequenceNoAsc(fileId)
                .stream()
                .map(section -> new DocumentSectionResponse(
                        section.getId(),
                        section.getSequenceNo(),
                        section.getPageNo(),
                        section.getSlideNo(),
                        section.getSectionTitle(),
                        section.getContent()
                ))
                .toList();
    }

    public List<DocumentImageResponse> listImages(Long userId, Long fileId) {
        validateAccess(userId, fileId);
        return documentImageRepository.findByFileIdOrderBySequenceNoAsc(fileId)
                .stream()
                .map(image -> new DocumentImageResponse(
                        image.getId(),
                        image.getSequenceNo(),
                        image.getPageNo(),
                        image.getSlideNo(),
                        image.getMediaType(),
                        image.getWidthPx(),
                        image.getHeightPx(),
                        image.getAnalysisStatus().name(),
                        image.getOcrText(),
                        image.getCaption(),
                        image.getErrorMessage()
                ))
                .toList();
    }

    public List<DocumentTableResponse> listTables(Long userId, Long fileId) {
        validateAccess(userId, fileId);
        return documentTableRepository.findByFileIdOrderBySequenceNoAsc(fileId)
                .stream()
                .map(table -> new DocumentTableResponse(
                        table.getId(),
                        table.getSequenceNo(),
                        table.getPageNo(),
                        table.getSlideNo(),
                        table.getTableTitle(),
                        table.getMarkdownContent()
                ))
                .toList();
    }

    private void validateAccess(Long userId, Long fileId) {
        var courseFile = courseFileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("knowledgebase", "Course file not found: " + fileId));
        courseAuthorizationService.requireMemberCourse(userId, courseFile.getCourse().getId());
    }
}
