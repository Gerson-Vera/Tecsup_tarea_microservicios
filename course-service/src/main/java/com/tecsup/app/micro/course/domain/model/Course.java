package com.tecsup.app.micro.course.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Course Domain Model (Core Business Entity)
 * Entidad de dominio pura, sin dependencias de frameworks
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Course {

    private Long id;
    private String title;
    private String description;
    private Boolean published;
    private LocalDateTime createdAt;

    /**
     * Valida que el curso tenga los datos mínimos requeridos
     */
    public boolean isValid() {
        return title != null && !title.trim().isEmpty();
    }

    /**
     * Publica el curso (regla de negocio)
     */
    public void publish() {
        this.published = true;
    }
}
