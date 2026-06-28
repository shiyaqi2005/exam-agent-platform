package com.examagent.knowledgebase.service;

import com.examagent.common.exception.AppException;
import com.examagent.common.exception.ResourceNotFoundException;
import com.examagent.knowledgebase.entity.AnalysisStatus;
import com.examagent.knowledgebase.entity.CourseFile;
import com.examagent.knowledgebase.entity.CourseFileStatus;
import com.examagent.knowledgebase.entity.DocumentImage;
import com.examagent.knowledgebase.entity.DocumentSection;
import com.examagent.knowledgebase.entity.DocumentTable;
import com.examagent.knowledgebase.entity.FileParseTask;
import com.examagent.knowledgebase.entity.ParseTaskStatus;
import com.examagent.knowledgebase.model.ImageAnalysisResult;
import com.examagent.knowledgebase.model.ParsedDocument;
import com.examagent.knowledgebase.model.ParsedImage;
import com.examagent.knowledgebase.parser.DocumentParser;
import com.examagent.knowledgebase.parser.DocumentParserRegistry;
import com.examagent.knowledgebase.repository.CourseFileRepository;
import com.examagent.knowledgebase.repository.DocumentImageRepository;
import com.examagent.knowledgebase.repository.DocumentSectionRepository;
import com.examagent.knowledgebase.repository.DocumentTableRepository;
import com.examagent.knowledgebase.repository.FileParseTaskRepository;
import com.examagent.knowledgebase.storage.ObjectStorageService;
import com.examagent.retrieval.service.RetrievalIndexSyncService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DocumentParseWorkflowService {

    private final FileParseTaskRepository fileParseTaskRepository;
    private final CourseFileRepository courseFileRepository;
    private final DocumentSectionRepository documentSectionRepository;
    private final DocumentImageRepository documentImageRepository;
    private final DocumentTableRepository documentTableRepository;
    private final DocumentParserRegistry documentParserRegistry;
    private final ObjectStorageService objectStorageService;
    private final ImageAnalysisService imageAnalysisService;
    private final DocumentChunkService documentChunkService;
    private final RetrievalIndexSyncService retrievalIndexSyncService;

    public DocumentParseWorkflowService(FileParseTaskRepository fileParseTaskRepository,
                                        CourseFileRepository courseFileRepository,
                                        DocumentSectionRepository documentSectionRepository,
                                        DocumentImageRepository documentImageRepository,
                                        DocumentTableRepository documentTableRepository,
                                        DocumentParserRegistry documentParserRegistry,
                                        ObjectStorageService objectStorageService,
                                        ImageAnalysisService imageAnalysisService,
                                        DocumentChunkService documentChunkService,
                                        RetrievalIndexSyncService retrievalIndexSyncService) {
        this.fileParseTaskRepository = fileParseTaskRepository;
        this.courseFileRepository = courseFileRepository;
        this.documentSectionRepository = documentSectionRepository;
        this.documentImageRepository = documentImageRepository;
        this.documentTableRepository = documentTableRepository;
        this.documentParserRegistry = documentParserRegistry;
        this.objectStorageService = objectStorageService;
        this.imageAnalysisService = imageAnalysisService;
        this.documentChunkService = documentChunkService;
        this.retrievalIndexSyncService = retrievalIndexSyncService;
    }

    @Async("documentParseExecutor")
    @Transactional
    public void processAsync(Long taskId) {
        process(taskId);
    }

    public void process(Long taskId) {
        FileParseTask task = fileParseTaskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("knowledgebase", "Parse task not found: " + taskId));
        CourseFile courseFile = task.getFile();
        task.setStatus(ParseTaskStatus.RUNNING);
        task.setStartedAt(OffsetDateTime.now());
        task.setFinishedAt(null);
        task.setErrorMessage(null);
        task.setWarningMessage(null);
        courseFile.setStatus(CourseFileStatus.PARSING);
        fileParseTaskRepository.save(task);
        courseFileRepository.save(courseFile);

        Path localFile = null;
        try {
            localFile = objectStorageService.downloadToTempFile(
                    courseFile.getStorageBucket(),
                    courseFile.getStoredObjectKey(),
                    courseFile.getOriginalFileName()
            );
            DocumentParser parser = documentParserRegistry.getParser(courseFile.getSourceType());
            ParsedDocument parsedDocument = parser.parse(courseFile, localFile);

            documentSectionRepository.deleteByFileId(courseFile.getId());
            documentImageRepository.deleteByFileId(courseFile.getId());
            documentTableRepository.deleteByFileId(courseFile.getId());

            List<DocumentSection> persistedSections = parsedDocument.sections().stream().map(section -> {
                DocumentSection entity = new DocumentSection();
                entity.setFile(courseFile);
                entity.setSequenceNo(section.sequenceNo());
                entity.setPageNo(section.pageNo());
                entity.setSlideNo(section.slideNo());
                entity.setSectionTitle(section.sectionTitle());
                entity.setContent(section.content());
                return documentSectionRepository.save(entity);
            }).toList();

            List<DocumentTable> persistedTables = parsedDocument.tables().stream().map(table -> {
                DocumentTable entity = new DocumentTable();
                entity.setFile(courseFile);
                entity.setSequenceNo(table.sequenceNo());
                entity.setPageNo(table.pageNo());
                entity.setSlideNo(table.slideNo());
                entity.setTableTitle(table.tableTitle());
                entity.setMarkdownContent(table.markdownContent());
                return documentTableRepository.save(entity);
            }).toList();

            List<String> warnings = new ArrayList<>(parsedDocument.warnings());
            List<DocumentImage> persistedImages = new ArrayList<>();
            for (ParsedImage parsedImage : parsedDocument.images()) {
                persistedImages.add(persistImage(courseFile, parsedImage, localFile, warnings));
            }

            List<com.examagent.knowledgebase.entity.DocumentChunk> chunks = documentChunkService.rebuildChunks(
                    courseFile,
                    persistedSections,
                    persistedImages,
                    persistedTables
            );
            try {
                retrievalIndexSyncService.syncFileChunks(courseFile, chunks);
                documentChunkService.markIndexed(chunks);
            } catch (RuntimeException exception) {
                documentChunkService.markIndexFailed(chunks, exception.getMessage());
                warnings.add(exception.getMessage());
            }

            boolean hasWarnings = !warnings.isEmpty();
            task.setStatus(hasWarnings ? ParseTaskStatus.PARTIAL : ParseTaskStatus.SUCCEEDED);
            task.setWarningMessage(hasWarnings ? String.join(System.lineSeparator(), warnings) : null);
            task.setFinishedAt(OffsetDateTime.now());
            courseFile.setStatus(hasWarnings ? CourseFileStatus.PARTIAL : CourseFileStatus.PARSED);
            fileParseTaskRepository.save(task);
            courseFileRepository.save(courseFile);
        } catch (Exception exception) {
            task.setStatus(ParseTaskStatus.FAILED);
            task.setErrorMessage(exception.getMessage());
            task.setFinishedAt(OffsetDateTime.now());
            courseFile.setStatus(CourseFileStatus.FAILED);
            fileParseTaskRepository.save(task);
            courseFileRepository.save(courseFile);
        } finally {
            if (localFile != null) {
                try {
                    Files.deleteIfExists(localFile);
                } catch (Exception ignored) {
                }
            }
        }
    }

    private DocumentImage persistImage(CourseFile courseFile, ParsedImage parsedImage, Path originalFile, List<String> warnings) {
        String objectKey = parsedImage.existingObjectKey();
        String bucket = parsedImage.existingBucket();
        Path analysisTarget = originalFile;
        if (parsedImage.content() != null) {
            objectKey = "courses/%d/extracted-images/%s/%d".formatted(
                    courseFile.getCourse().getId(),
                    UUID.randomUUID(),
                    parsedImage.sequenceNo()
            );
            var storedObject = objectStorageService.store(parsedImage.content(), parsedImage.mediaType(), objectKey);
            objectKey = storedObject.objectKey();
            bucket = storedObject.bucket();
            analysisTarget = objectStorageService.downloadToTempFile(bucket, objectKey, "image-" + parsedImage.sequenceNo());
        }

        DocumentImage image = new DocumentImage();
        image.setFile(courseFile);
        image.setSequenceNo(parsedImage.sequenceNo());
        image.setPageNo(parsedImage.pageNo());
        image.setSlideNo(parsedImage.slideNo());
        image.setStoredObjectKey(objectKey);
        image.setStorageBucket(bucket);
        image.setMediaType(parsedImage.mediaType());
        image.setWidthPx(parsedImage.widthPx());
        image.setHeightPx(parsedImage.heightPx());

        try {
            ImageAnalysisResult analysisResult = imageAnalysisService.analyze(analysisTarget, parsedImage.mediaType());
            image.setAnalysisStatus(AnalysisStatus.COMPLETED);
            image.setOcrText(analysisResult.ocrText());
            image.setCaption(analysisResult.caption());
        } catch (AppException exception) {
            image.setAnalysisStatus(AnalysisStatus.FAILED);
            image.setErrorMessage(exception.getReason());
            warnings.add(exception.getReason());
        } finally {
            image = documentImageRepository.save(image);
            if (parsedImage.content() != null) {
                try {
                    Files.deleteIfExists(analysisTarget);
                } catch (Exception ignored) {
                }
            }
        }
        return image;
    }
}
