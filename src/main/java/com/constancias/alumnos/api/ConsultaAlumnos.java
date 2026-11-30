package com.constancias.alumnos.api;
import java.util.List;
import java.util.UUID;
public interface ConsultaAlumnos {
 List<AlumnoResumen> buscar(String fragmento);
 InscripcionConfirmada confirmar(UUID alumnoId);
}
