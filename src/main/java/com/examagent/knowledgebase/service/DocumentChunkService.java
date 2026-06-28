package com.examagent.knowledgebase.service;

import com.examagent.knowledgebase.entity.CourseFile;
import com.examagent.knowledgebase.entity.DocumentChunk;
import com.examagent.knowledgebase.entity.DocumentChunkContentType;
import com.examagent.knowledgebase.entity.DocumentChunkIndexStatus;
import com.examagent.knowledgebase.entity.DocumentImage;
import com.examagent.knowledgebase.entity.DocumentSection;
import com.examagent.knowledgebase.entity.DocumentTable;
import com.examagent.knowledgebase.repository.DocumentChunkRepository;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class DocumentChunkService {

    private final DocumentChunkRepository documentChunkRepository;

    public DocumentChunkService(DocumentChunkRepository documentChunkRepository) {
        this.documentChunkRepository = documentChunkRepository;
    }

    public List<DocumentChunk> rebuildChunks(CourseFile courseFile,
                                             List<DocumentSection> sections,
                                             List<DocumentImage> images,
                                             List<DocumentTable> tables) {
        documentChunkRepository.deleteByFileId(courseFile.getId());
        List<DocumentChunk> chunks = new ArrayList<>();

        int sequence = 1;
        for (DocumentSection section : sections) {
            DocumentChunk chunk = new DocumentChunk();
            chunk.setChunkId(generateChunkId(courseFile, "text", section.getSequenceNo()));
            chunk.setFile(courseFile);
            chunk.setCourse(courseFile.getCourse());
            chunk.setUser(courseFile.getUploadedByUser());
            chunk.setSequenceNo(sequence++);
            chunk.setContentType(DocumentChunkContentType.TEXT);
            chunk.setTitle(section.getSectionTitle());
            chunk.setChapterTitle(section.getSectionTitle());
            chunk.setPageNo(section.getPageNo());
            chunk.setSlideNo(section.getSlideNo());
            chunk.setContent(section.getContent());
            chunk.setIndexStatus(DocumentChunkIndexStatus.PENDING);
            chunks.add(chunk);
        }

        for (DocumentTable table : tables) {
            DocumentChunk chunk = new DocumentChunk();
            chunk.setChunkId(generateChunkId(courseFile, "table", table.getSequenceNo()));
            chunk.setFile(courseFile);
            chunk.setCourse(courseFile.getCourse());
            chunk.setUser(courseFile.getUploadedByUser());
            chunk.setSequenceNo(sequence++);
            chunk.setContentType(DocumentChunkContentType.TABLE);
            chunk.setTitle(table.getTableTitle());
            chunk.setPageNo(table.getPageNo());
            chunk.setSlideNo(table.getSlideNo());
            chunk.setContent(table.getMarkdownContent());
            chunk.setIndexStatus(DocumentChunkIndexStatus.PENDING);
            chunks.add(chunk);
        }

        for (DocumentImage image : images) {
            DocumentChunk chunk = new DocumentChunk();
            chunk.setChunkId(generateChunkId(courseFile, "image", image.getSequenceNo()));
            chunk.setFile(courseFile);
            chunk.setCourse(courseFile.getCourse());
            chunk.setUser(courseFile.getUploadedByUser());
            chunk.setSequenceNo(sequence++);
            chunk.setContentType(DocumentChunkContentType.IMAGE);
            chunk.setTitle("Image " + image.getSequenceNo());
            chunk.setPageNo(image.getPageNo());
            chunk.setSlideNo(image.getSlideNo());
            chunk.setContent(buildImageContent(image));
            chunk.setOcrText(image.getOcrText());
            chunk.setCaption(image.getCaption());
            chunk.setIndexStatus(DocumentChunkIndexStatus.PENDING);
            chunks.add(chunk);
        }

        return documentChunkRepository.saveAll(chunks);
    }

    public void markIndexed(List<DocumentChunk> chunks) {
        OffsetDateTime now = OffsetDateTime.now();
        chunks.forEach(chunk -> {
            chunk.setIndexStatus(DocumentChunkIndexStatus.INDEXED);
            chunk.setIndexedAt(now);
            chunk.setIndexErrorMessage(null);
        });
        documentChunkRepository.saveAll(chunks);
    }

    public void markIndexFailed(List<DocumentChunk> chunks, String errorMessage) {
        chunks.forEach(chunk -> {
            chunk.setIndexStatus(DocumentChunkIndexStatus.FAILED);
            chunk.setIndexErrorMessage(errorMessage);
        });
        documentChunkRepository.saveAll(chunks);
    }

    private String buildImageContent(DocumentImage image) {
        StringBuilder content = new StringBuilder("Image content");
        if (image.getCaption() != null && !image.getCaption().isBlank()) {
            content.append(System.lineSeparator()).append("Caption: ").append(image.getCaption());
        }
        if (image.getOcrText() != null && !image.getOcrText().isBlank()) {
            content.append(System.lineSeparator()).append("OCR: ").append(image.getOcrText());
        }
        return content.toString();
    }

    private String generateChunkId(CourseFile courseFile, String type, Integer sequenceNo) {
        return "file-%d-%s-%d-%s".formatted(courseFile.getId(), type, sequenceNo, UUID.randomUUID().toString().substring(0, 8));
    }
}
