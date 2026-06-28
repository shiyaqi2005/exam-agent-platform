package com.examagent.note.entity;

import com.examagent.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "knowledge_note_versions")
public class KnowledgeNoteVersion extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "note_id", nullable = false)
    private KnowledgeNote note;

    @Column(name = "version_no", nullable = false)
    private Integer versionNo;

    @Column(name = "retrieval_query", nullable = false, columnDefinition = "TEXT")
    private String retrievalQuery;

    @Column(name = "source_chunk_count", nullable = false)
    private Integer sourceChunkCount;

    @Column(name = "markdown_content", nullable = false, columnDefinition = "TEXT")
    private String markdownContent;
}
