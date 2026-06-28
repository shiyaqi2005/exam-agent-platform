CREATE TABLE document_chunks (
    id BIGSERIAL PRIMARY KEY,
    chunk_id VARCHAR(128) NOT NULL UNIQUE,
    file_id BIGINT NOT NULL REFERENCES course_files(id),
    course_id BIGINT NOT NULL REFERENCES courses(id),
    user_id BIGINT NOT NULL REFERENCES users(id),
    chapter_id BIGINT REFERENCES chapters(id),
    knowledge_point_id BIGINT REFERENCES knowledge_points(id),
    sequence_no INTEGER NOT NULL,
    content_type VARCHAR(32) NOT NULL,
    title VARCHAR(255),
    chapter_title VARCHAR(255),
    page_no INTEGER,
    slide_no INTEGER,
    content TEXT NOT NULL,
    ocr_text TEXT,
    caption TEXT,
    index_status VARCHAR(32) NOT NULL,
    indexed_at TIMESTAMP WITH TIME ZONE,
    index_error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE retrieval_index_sync_logs (
    id BIGSERIAL PRIMARY KEY,
    file_id BIGINT NOT NULL REFERENCES course_files(id),
    status VARCHAR(32) NOT NULL,
    chunk_count INTEGER NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE,
    finished_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_document_chunks_file_id ON document_chunks(file_id);
CREATE INDEX idx_document_chunks_course_id ON document_chunks(course_id);
CREATE INDEX idx_document_chunks_user_id ON document_chunks(user_id);
CREATE INDEX idx_document_chunks_index_status ON document_chunks(index_status);
CREATE INDEX idx_retrieval_sync_logs_file_id ON retrieval_index_sync_logs(file_id);
