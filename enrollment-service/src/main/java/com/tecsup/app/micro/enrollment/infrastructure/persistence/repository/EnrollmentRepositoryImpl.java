package com.tecsup.app.micro.enrollment.infrastructure.persistence.repository;

import com.tecsup.app.micro.enrollment.domain.model.Enrollment;
import com.tecsup.app.micro.enrollment.domain.model.EnrollmentStatus;
import com.tecsup.app.micro.enrollment.domain.repository.EnrollmentRepository;
import com.tecsup.app.micro.enrollment.infrastructure.persistence.entity.EnrollmentEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador de persistencia: implementa el puerto del dominio con JPA
 */
@Repository
@RequiredArgsConstructor
public class EnrollmentRepositoryImpl implements EnrollmentRepository {

    private final JpaEnrollmentRepository jpaEnrollmentRepository;

    @Override
    public Optional<Enrollment> findById(Long id) {
        return jpaEnrollmentRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Enrollment> findByUserId(Long userId) {
        return jpaEnrollmentRepository.findByUserId(userId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Enrollment> findAll() {
        return jpaEnrollmentRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Enrollment save(Enrollment enrollment) {
        EnrollmentEntity entity = toEntity(enrollment);
        return toDomain(jpaEnrollmentRepository.save(entity));
    }

    private Enrollment toDomain(EnrollmentEntity entity) {
        return Enrollment.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .courseId(entity.getCourseId())
                .status(EnrollmentStatus.valueOf(entity.getStatus()))
                .createdAt(entity.getCreatedAt())
                .build();
    }

    private EnrollmentEntity toEntity(Enrollment enrollment) {
        return EnrollmentEntity.builder()
                .id(enrollment.getId())
                .userId(enrollment.getUserId())
                .courseId(enrollment.getCourseId())
                .status(enrollment.getStatus().name())
                .createdAt(enrollment.getCreatedAt())
                .build();
    }
}
