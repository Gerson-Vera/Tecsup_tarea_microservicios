package com.tecsup.app.micro.course.domain.exception;

public class CourseNotFoundException extends RuntimeException {

    public CourseNotFoundException(Long id) {
        super("Curso no encontrado con id: " + id);
    }
}
