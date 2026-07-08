-- ============================================
-- Migration: V1__CREATE_TABLES
-- Description: Crear tabla notifications
-- Database: notificationdb (Docker container: postgres-notification-dev)
-- ============================================

CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,             -- NULL = notificación general (broadcast), ej. curso publicado
    message TEXT NOT NULL,
    sent BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE notifications IS 'Notificaciones del LMS - BD independiente del microservicio notification-service';
