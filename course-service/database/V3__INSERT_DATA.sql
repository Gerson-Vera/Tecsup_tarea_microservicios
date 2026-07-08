-- ============================================
-- Migration: V3__INSERT_DATA
-- Description: Datos de ejemplo para courses
-- ============================================

INSERT INTO courses (title, description, published) VALUES
('Arquitectura de Microservicios', 'Migración de monolito a microservicios con Spring Boot, RestTemplate y Kafka', TRUE),
('Spring Boot Fundamentals', 'Curso base de Spring Boot 3', TRUE),
('Apache Kafka para Desarrolladores', 'Mensajería asíncrona basada en eventos', FALSE);
