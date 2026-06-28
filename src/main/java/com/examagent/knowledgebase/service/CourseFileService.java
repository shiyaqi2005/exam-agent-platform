package com.examagent.knowledgebase.service;

import com.examagent.common.exception.ConflictException;
import com.examagent.common.exception.ResourceNotFoundException;
import com.examagent.course.service.CourseAuthorizationService;
import com.examagent.knowledgebase.entity.CourseFile;
import com.examagent.knowledgebase.entity.CourseFileStatus;
import com.examagent.knowledgebase.entity.DocumentSourceType;
import com.examagent.knowledgebase.entity.FileParseTask;
import com.examagent.knowledgebase.entity.ParseTaskStatus;
import com.examagent.knowledgebase.parser.DocumentParser;
import com.examagent.knowledgebase.parser.DocumentParserRegistry;
import com.examagent.knowledgebase.repository.CourseFileRepository;
import com.examagent.knowledgebase.repository.FileParseTaskRepository;
import com.examagent.knowledgebase.storage.ObjectStorageService;
import com.examagent.knowledgebase.vo.CourseFileResponse;
import com.examagent.knowledgebase.vo.FileParseTaskResponse;
import com.examagent.user.entity.UserAccount;
import com.examagent.user.repository.UserAccountRepository;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CourseFileService {

    private final CourseAuthorizationService courseAuthorizationService;
    private final UserAccountRepository userAccountRepository;
    private final CourseFileRepository courseFileRepository;
    private final FileParseTaskRepository fileParseTaskRepository;
    private final DocumentSourceTypeResolver documentSourceTypeResolver;
    private final ObjectStorageService objectStorageService;
    private final DocumentParserRegistry documentParserRegistry;
    private final DocumentParseWorkflowService documentParseWorkflowService;

    public CourseFileService(CourseAuthorizationService courseAuthorizationService,
                             UserAccountRepository userAccountRepository,
                             CourseFileRepository courseFileRepository,
                             FileParseTaskRepository fileParseTaskRepository,
                             DocumentSourceTypeResolver documentSourceTypeResolver,
                             ObjectStorageService objectStorageService,
                             DocumentParserRegistry documentParserRegistry,
                             DocumentParseWorkflowService documentParseWorkflowService) {
        this.courseAuthorizationService = courseAuthorizationService;
        this.userAccountRepository = userAccountRepository;
        this.courseFileRepository = courseFileRepository;
        this.fileParseTaskRepository = fileParseTaskRepository;
        this.documentSourceTypeResolver = documentSourceTypeResolver;
        this.objectStorageService = objectStorageService;
        this.documentParserRegistry = documentParserRegistry;
        this.documentParseWorkflowService = documentParseWorkflowService;
    }

    @Transactional
    public CourseFileResponse upload(Long userId, Long courseId, MultipartFile multipartFile) {
        if (multipartFile.isEmpty()) {
            throw new ConflictException("knowledgebase", "Uploaded file cannot be empty");
        }
        var course = courseAuthorizationService.requireMemberCourse(userId, courseId);
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("user", "User not found: " + userId));
        String originalFileName = multipartFile.getOriginalFilename() != null
                ? multipartFile.getOriginalFilename()
                : "unnamed-file";
        DocumentSourceType sourceType = documentSourceTypeResolver.resolve(originalFileName, multipartFile.getContentType());
        String mediaType = multipartFile.getContentType() != null ? multipartFile.getContentType() : "application/octet-stream";
        String objectKey = "courses/%d/uploads/%s/%s".formatted(
                courseId,
                UUID.randomUUID(),
                sanitizeFileName(originalFileName)
        );

        try {
            var storedObject = objectStorageService.store(
                    multipartFile.getInputStream(),
                    multipartFile.getSize(),
                    mediaType,
                    objectKey
            );
            CourseFile courseFile = new CourseFile();
            courseFile.setCourse(course);
            courseFile.setUploadedByUser(user);
            courseFile.setOriginalFileName(originalFileName);
            courseFile.setStoredObjectKey(storedObject.objectKey());
            courseFile.setStorageBucket(storedObject.bucket());
            courseFile.setMediaType(mediaType);
            courseFile.setFileSize(multipartFile.getSize());
            courseFile.setSourceType(sourceType);
            courseFile.setStatus(CourseFileStatus.UPLOADED);
            courseFileRepository.saveAndFlush(courseFile);

            FileParseTask task = createParseTask(courseFile);
            courseFile.setLatestParseTaskId(task.getId());
            courseFileRepository.saveAndFlush(courseFile);
            documentParseWorkflowService.processAsync(task.getId());
            return toResponse(courseFile);
        } catch (IOException exception) {
            throw new ConflictException("knowledgebase", "Failed to read uploaded file stream: " + exception.getMessage());
        }
    }

    public List<CourseFileResponse> listByCourse(Long userId, Long courseId) {
        courseAuthorizationService.requireMemberCourse(userId, courseId);
        return courseFileRepository.findByCourseIdOrderByCreatedAtDesc(courseId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CourseFileResponse getFile(Long userId, Long fileId) {
        CourseFile courseFile = getAuthorizedFile(userId, fileId);
        return toResponse(courseFile);
    }

    public FileParseTaskResponse getLatestParseTask(Long userId, Long fileId) {
        getAuthorizedFile(userId, fileId);
        FileParseTask task = fileParseTaskRepository.findTopByFileIdOrderByCreatedAtDesc(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("knowledgebase", "Parse task not found for file: " + fileId));
        return toResponse(task);
    }

    @Transactional
    public FileParseTaskResponse reparse(Long userId, Long fileId) {
        CourseFile courseFile = getAuthorizedFile(userId, fileId);
        FileParseTask task = createParseTask(courseFile);
        courseFile.setLatestParseTaskId(task.getId());
        courseFile.setStatus(CourseFileStatus.UPLOADED);
        courseFileRepository.saveAndFlush(courseFile);
        documentParseWorkflowService.processAsync(task.getId());
        return toResponse(task);
    }

    private FileParseTask createParseTask(CourseFile courseFile) {
        DocumentParser parser = documentParserRegistry.getParser(courseFile.getSourceType());
        FileParseTask task = new FileParseTask();
        task.setFile(courseFile);
        task.setStatus(ParseTaskStatus.PENDING);
        task.setParserName(parser.parserName());
        fileParseTaskRepository.saveAndFlush(task);
        return task;
    }

    private CourseFile getAuthorizedFile(Long userId, Long fileId) {
        CourseFile courseFile = courseFileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("knowledgebase", "Course file not found: " + fileId));
        courseAuthorizationService.requireMemberCourse(userId, courseFile.getCourse().getId());
        return courseFile;
    }

    private CourseFileResponse toResponse(CourseFile courseFile) {
        return new CourseFileResponse(
                courseFile.getId(),
                courseFile.getCourse().getId(),
                courseFile.getUploadedByUser().getId(),
                courseFile.getOriginalFileName(),
                courseFile.getMediaType(),
                courseFile.getFileSize(),
                courseFile.getSourceType(),
                courseFile.getStatus(),
                courseFile.getLatestParseTaskId(),
                courseFile.getCreatedAt(),
                courseFile.getUpdatedAt()
        );
    }

    private FileParseTaskResponse toResponse(FileParseTask task) {
        return new FileParseTaskResponse(
                task.getId(),
                task.getFile().getId(),
                task.getStatus(),
                task.getParserName(),
                task.getErrorMessage(),
                task.getWarningMessage(),
                task.getStartedAt(),
                task.getFinishedAt(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }

    private String sanitizeFileName(String fileName) {
        return fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
