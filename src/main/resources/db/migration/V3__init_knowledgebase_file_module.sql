CREATE TABLE course_files (
    id BIGSERIAL PRIMARY KEY,
    course_id BIGINT NOT NULL REFERENCES courses(id),
    uploaded_by_user_id BIGINT NOT NULL REFERENCES users(id),
    original_file_name VARCHAR(255) NOT NULL,
    stored_object_key VARCHAR(512) NOT NULL,
    storage_bucket VARCHAR(128) NOT NULL,
    media_type VARCHAR(128) NOT NULL,
    file_size BIGINT NOT NULL,
    source_type VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    latest_parse_task_id BIGINT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE file_parse_tasks (
    id BIGSERIAL PRIMARY KEY,
    file_id BIGINT NOT NULL REFERENCES course_files(id),
    status VARCHAR(32) NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE,
    finished_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT,
    warning_message TEXT,
    parser_name VARCHAR(128) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

ALTER TABLE course_files
    ADD CONSTRAINT fk_course_files_latest_parse_task
    FOREIGN KEY (latest_parse_task_id) REFERENCES file_parse_tasks(id);

CREATE TABLE document_sections (
    id BIGSERIAL PRIMARY KEY,
    file_id BIGINT NOT NULL REFERENCES course_files(id),
    sequence_no INTEGER NOT NULL,
    page_no INTEGER,
    slide_no INTEGER,
    section_title VARCHAR(255),
    content TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE document_images (
    id BIGSERIAL PRIMARY KEY,
    file_id BIGINT NOT NULL REFERENCES course_files(id),
    sequence_no INTEGER NOT NULL,
    page_no INTEGER,
    slide_no INTEGER,
    stored_object_key VARCHAR(512) NOT NULL,
    storage_bucket VARCHAR(128) NOT NULL,
    media_type VARCHAR(128) NOT NULL,
    width_px INTEGER,
    height_px INTEGER,
    analysis_status VARCHAR(32) NOT NULL,
    ocr_text TEXT,
    caption TEXT,
    error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE document_tables (
    id BIGSERIAL PRIMARY KEY,
    file_id BIGINT NOT NULL REFERENCES course_files(id),
    sequence_no INTEGER NOT NULL,
    page_no INTEGER,
    slide_no INTEGER,
    table_title VARCHAR(255),
    markdown_content TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_course_files_course_id ON course_files(course_id);
CREATE INDEX idx_file_parse_tasks_file_id ON file_parse_tasks(file_id);
CREATE INDEX idx_document_sections_file_id ON document_sections(file_id);
CREATE INDEX idx_document_images_file_id ON document_images(file_id);
CREATE INDEX idx_document_tables_file_id ON document_tables(file_id);
