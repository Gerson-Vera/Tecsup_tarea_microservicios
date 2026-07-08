-- ============================================
-- Migration: V2__ADD_INDEXES
-- Description: Índices para la tabla payments
-- ============================================

CREATE INDEX idx_payments_enrollment_id ON payments(enrollment_id);
CREATE INDEX idx_payments_status ON payments(status);
