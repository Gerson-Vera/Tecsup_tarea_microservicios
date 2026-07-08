package com.tecsup.app.micro.enrollment.domain.repository;

import com.tecsup.app.micro.enrollment.domain.model.Enrollment;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida (repositorio de dominio)
 */
public interface EnrollmentRepository {

    Optional<Enrollment> findById(Long id);

    List<Enrollment> findByUserId(Long userId);

    List<Enrollment> findAll();

    Enrollment save(Enrollment enrollment);
}
