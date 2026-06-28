package com.examagent.knowledgebase.entity;

import com.examagent.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "document_images")
public class DocumentImage extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "file_id", nullable = false)
    private CourseFile file;

    @Column(name = "sequence_no", nullable = false)
    private Integer sequenceNo;

    @Column(name = "page_no")
    private Integer pageNo;

    @Column(name = "slide_no")
    private Integer slideNo;

    @Column(name = "stored_object_key", nullable = false, length = 512)
    private String storedObjectKey;

    @Column(name = "storage_bucket", nullable = false, length = 128)
    private String storageBucket;

    @Column(name = "media_type", nullable = false, length = 128)
    private String mediaType;

    @Column(name = "width_px")
    private Integer widthPx;

    @Column(name = "height_px")
    private Integer heightPx;

    @Enumerated(EnumType.STRING)
    @Column(name = "analysis_status", nullable = false, length = 32)
    private AnalysisStatus analysisStatus;

    @Column(name = "ocr_text", columnDefinition = "TEXT")
    private String ocrText;

    @Column(name = "caption", columnDefinition = "TEXT")
    private String caption;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
}
