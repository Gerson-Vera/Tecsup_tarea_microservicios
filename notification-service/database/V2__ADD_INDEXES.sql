-- ============================================
-- Migration: V2__ADD_INDEXES
-- Description: Índices para la tabla notifications
-- ============================================

CREATE INDEX idx_notifications_user_id ON notifications(user_id);
CREATE INDEX idx_notifications_created_at ON notifications(created_at);
