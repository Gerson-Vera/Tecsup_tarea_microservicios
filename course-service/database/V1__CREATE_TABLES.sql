-- ============================================
-- Migration: V1__CREATE_TABLES
-- Description: Crear tabla courses
-- Database: coursedb (Docker container: postgres-course-dev)
-- ============================================

CREATE TABLE courses (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    published BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_title_not_empty CHECK (LENGTH(TRIM(title)) > 0)
);

COMMENT ON TABLE courses IS 'Cursos del LMS - BD independiente del microservicio course-service';
