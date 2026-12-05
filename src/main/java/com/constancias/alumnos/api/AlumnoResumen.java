package com.constancias.alumnos.api;
import java.util.UUID;

/**
 * Representa los datos básicos de un alumno para mostrarlo en resultados de búsqueda.
 *
 * @param id identificador único del alumno
 * @param matricula matrícula del alumno
 * @param nombreCompleto nombre completo del alumno
 */
public record AlumnoResumen(UUID id, String matricula, String nombreCompleto) {}
