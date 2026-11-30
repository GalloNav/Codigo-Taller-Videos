package com.constancias.alumnos.api;
import java.util.UUID;
public record InscripcionConfirmada(UUID alumnoId, UUID inscripcionId, String matricula,
 String nombreCompleto, String carrera, short semestre, String periodoClave) {}
