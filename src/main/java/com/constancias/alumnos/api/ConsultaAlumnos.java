package com.constancias.alumnos.api;
import java.util.List;
import java.util.UUID;

/**
 * Define las operaciones de búsqueda de alumnos y confirmación de sus inscripciones.
 */
public interface ConsultaAlumnos {

 /**
  * Busca alumnos por coincidencia con un fragmento de matrícula.
  *
  * @param fragmento texto que debe aparecer en la matrícula
  * @return alumnos coincidentes; vacía si no hay coincidencias
  */
 List<AlumnoResumen> buscar(String fragmento);

 /**
  * Confirma que el alumno tiene una inscripción vigente válida para emitir una constancia.
  *
  * @param alumnoId identificador del alumno
  * @return datos del alumno y de la inscripción confirmada
  * @throws NullPointerException si {@code alumnoId} es {@code null}
  * @throws java.util.NoSuchElementException si no existe el alumno
  * @throws IllegalStateException si no tiene exactamente una inscripción vigente válida
  */
 InscripcionConfirmada confirmar(UUID alumnoId);
}
