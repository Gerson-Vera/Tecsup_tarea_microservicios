package com.tecsup.app.micro.course.application.service;

import com.tecsup.app.micro.course.domain.exception.CourseNotFoundException;
import com.tecsup.app.micro.course.domain.exception.InvalidCourseDataException;
import com.tecsup.app.micro.course.domain.model.Course;
import com.tecsup.app.micro.course.domain.repository.CourseRepository;
import com.tecsup.app.micro.course.infrastructure.messaging.producer.CourseEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de Aplicación de Cursos
 * Orquesta los casos de uso y maneja las transacciones
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CourseApplicationService {

    private final CourseRepository courseRepository;
    private final CourseEventProducer courseEventProducer;

    @Transactional(readOnly = true)
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));
    }

    @Transactional
    public Course createCourse(Course course) {
        if (!course.isValid()) {
            throw new InvalidCourseDataException("El título del curso es obligatorio");
        }
        course.setPublished(false);
        Course created = courseRepository.save(course);
        log.info("Curso creado con id: {}", created.getId());
        return created;
    }

    /**
     * Caso de uso: Publicar curso.
     * Cambia el estado a publicado y emite CoursePublishedEvent a Kafka.
     */
    @Transactional
    public Course publishCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));

        if (Boolean.TRUE.equals(course.getPublished())) {
            log.info("El curso {} ya estaba publicado", id);
            return course;
        }

        course.publish();
        Course published = courseRepository.save(course);

        courseEventProducer.publishCoursePublished(published);
        return published;
    }
}
