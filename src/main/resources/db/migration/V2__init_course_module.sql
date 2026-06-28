CREATE TABLE courses (
    id BIGSERIAL PRIMARY KEY,
    course_code VARCHAR(64) UNIQUE,
    title VARCHAR(128) NOT NULL,
    description TEXT,
    status VARCHAR(32) NOT NULL,
    owner_user_id BIGINT NOT NULL REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE chapters (
    id BIGSERIAL PRIMARY KEY,
    course_id BIGINT NOT NULL REFERENCES courses(id),
    parent_chapter_id BIGINT REFERENCES chapters(id),
    title VARCHAR(128) NOT NULL,
    description TEXT,
    sort_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE knowledge_points (
    id BIGSERIAL PRIMARY KEY,
    course_id BIGINT NOT NULL REFERENCES courses(id),
    chapter_id BIGINT REFERENCES chapters(id),
    parent_knowledge_point_id BIGINT REFERENCES knowledge_points(id),
    name VARCHAR(128) NOT NULL,
    description TEXT,
    importance INTEGER NOT NULL,
    sort_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE knowledge_point_edges (
    id BIGSERIAL PRIMARY KEY,
    course_id BIGINT NOT NULL REFERENCES courses(id),
    source_knowledge_point_id BIGINT NOT NULL REFERENCES knowledge_points(id),
    target_knowledge_point_id BIGINT NOT NULL REFERENCES knowledge_points(id),
    relation_type VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_knowledge_point_edge UNIQUE (
        source_knowledge_point_id,
        target_knowledge_point_id,
        relation_type
    )
);

CREATE TABLE exams (
    id BIGSERIAL PRIMARY KEY,
    course_id BIGINT NOT NULL UNIQUE REFERENCES courses(id),
    title VARCHAR(128) NOT NULL,
    exam_date TIMESTAMP WITH TIME ZONE NOT NULL,
    scope_description TEXT NOT NULL,
    key_chapters TEXT,
    question_type_requirements TEXT,
    notes TEXT,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE user_courses (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    course_id BIGINT NOT NULL REFERENCES courses(id),
    role VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_user_course UNIQUE (user_id, course_id)
);

CREATE TABLE study_profiles (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    course_id BIGINT NOT NULL REFERENCES courses(id),
    current_stage VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    overall_progress NUMERIC(5, 2) NOT NULL DEFAULT 0.00,
    last_studied_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_study_profile UNIQUE (user_id, course_id)
);

CREATE INDEX idx_chapters_course_id ON chapters(course_id);
CREATE INDEX idx_knowledge_points_course_id ON knowledge_points(course_id);
CREATE INDEX idx_knowledge_points_chapter_id ON knowledge_points(chapter_id);
CREATE INDEX idx_exams_course_id ON exams(course_id);
CREATE INDEX idx_user_courses_user_id ON user_courses(user_id);
CREATE INDEX idx_user_courses_course_id ON user_courses(course_id);
CREATE INDEX idx_study_profiles_user_id ON study_profiles(user_id);
CREATE INDEX idx_study_profiles_course_id ON study_profiles(course_id);
