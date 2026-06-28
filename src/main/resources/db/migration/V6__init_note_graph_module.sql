CREATE TABLE knowledge_notes (
    id BIGSERIAL PRIMARY KEY,
    course_id BIGINT NOT NULL REFERENCES courses(id),
    chapter_id BIGINT REFERENCES chapters(id),
    knowledge_point_id BIGINT REFERENCES knowledge_points(id),
    title VARCHAR(255) NOT NULL,
    latest_version_no INTEGER NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE knowledge_note_versions (
    id BIGSERIAL PRIMARY KEY,
    note_id BIGINT NOT NULL REFERENCES knowledge_notes(id),
    version_no INTEGER NOT NULL,
    retrieval_query TEXT NOT NULL,
    source_chunk_count INTEGER NOT NULL,
    markdown_content TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_knowledge_note_version UNIQUE (note_id, version_no)
);

CREATE TABLE note_source_chunks (
    id BIGSERIAL PRIMARY KEY,
    note_version_id BIGINT NOT NULL REFERENCES knowledge_note_versions(id),
    chunk_id BIGINT NOT NULL REFERENCES document_chunks(id),
    rank_no INTEGER NOT NULL,
    score DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE knowledge_graph_versions (
    id BIGSERIAL PRIMARY KEY,
    course_id BIGINT NOT NULL REFERENCES courses(id),
    chapter_id BIGINT REFERENCES chapters(id),
    title VARCHAR(255) NOT NULL,
    version_no INTEGER NOT NULL,
    source_chunk_count INTEGER NOT NULL,
    graph_json TEXT NOT NULL,
    mermaid_mindmap TEXT NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_knowledge_notes_course_id ON knowledge_notes(course_id);
CREATE INDEX idx_knowledge_notes_chapter_id ON knowledge_notes(chapter_id);
CREATE INDEX idx_knowledge_notes_knowledge_point_id ON knowledge_notes(knowledge_point_id);
CREATE INDEX idx_knowledge_note_versions_note_id ON knowledge_note_versions(note_id);
CREATE INDEX idx_note_source_chunks_note_version_id ON note_source_chunks(note_version_id);
CREATE INDEX idx_knowledge_graph_versions_course_id ON knowledge_graph_versions(course_id);
CREATE INDEX idx_knowledge_graph_versions_chapter_id ON knowledge_graph_versions(chapter_id);
