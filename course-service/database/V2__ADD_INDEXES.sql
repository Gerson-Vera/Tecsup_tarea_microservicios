-- ============================================
-- Migration: V2__ADD_INDEXES
-- Description: Índices para la tabla courses
-- ============================================

CREATE INDEX idx_courses_published ON courses(published);
CREATE INDEX idx_courses_created_at ON courses(created_at);
