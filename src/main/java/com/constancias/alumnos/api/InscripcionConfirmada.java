package com.constancias.alumnos.api;
import java.util.UUID;

/**
 * Contiene los datos del alumno y de la inscripción confirmada para emitir una constancia.
 *
 * @param alumnoId identificador único del alumno
 * @param inscripcionId identificador único de la inscripción confirmada
 * @param matricula matrícula del alumno
 * @param nombreCompleto nombre completo del alumno
 * @param carrera carrera académica del alumno
 * @param semestre semestre registrado en la inscripción
 * @param periodoClave clave del periodo de la inscripción
 */
public record InscripcionConfirmada(UUID alumnoId, UUID inscripcionId, String matricula,
 String nombreCompleto, String carrera, short semestre, String periodoClave) {}
