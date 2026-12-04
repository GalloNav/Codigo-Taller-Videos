package com.constancias.alumnos.application;
import com.constancias.alumnos.api.*;
import com.constancias.alumnos.infrastructure.persistence.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/**
 * Implementa las consultas y confirmaciones de alumnos usando repositorios JPA.
 */
@Service
@Transactional(readOnly=true)
public class ConsultaAlumnosJpa implements ConsultaAlumnos {
 private final AlumnoRepository alumnos;
 private final InscripcionRepository inscripciones;

 /**
  * Crea el servicio con los repositorios de alumnos e inscripciones.
  *
  * @param alumnos repositorio de alumnos
  * @param inscripciones repositorio de inscripciones
  */
 public ConsultaAlumnosJpa(AlumnoRepository alumnos, InscripcionRepository inscripciones) {
  this.alumnos=alumnos; this.inscripciones=inscripciones;
 }

 /**
  * Busca hasta veinte alumnos por una coincidencia parcial, sin distinguir mayúsculas.
  *
  * @param fragmento texto que debe aparecer en la matrícula; si es {@code null} o está en blanco,
  *                  no se realiza ninguna búsqueda
  * @return alumnos coincidentes ordenados por matrícula; vacía si no hay coincidencias
  */
 public List<AlumnoResumen> buscar(String fragmento) {
  if(fragmento==null || fragmento.isBlank()) return List.of();
  return alumnos.findTop20ByMatriculaContainingIgnoreCaseOrderByMatriculaAsc(fragmento.trim())
   .stream().map(a->new AlumnoResumen(a.getId(),a.getMatricula(),a.getNombreCompleto())).toList();
 }

 /**
  * Verifica que el alumno exista y tenga exactamente una inscripción vigente válida.
  *
  * @param alumnoId identificador del alumno
  * @return datos del alumno y de su inscripción confirmada
  * @throws NullPointerException si {@code alumnoId} es {@code null}
  * @throws NoSuchElementException si no se encontró el alumno
  * @throws IllegalStateException si no tiene exactamente una inscripción vigente válida
  */
 public InscripcionConfirmada confirmar(UUID alumnoId) {
  Objects.requireNonNull(alumnoId,"Seleccione un alumno");
  alumnos.findById(alumnoId).orElseThrow(()->new NoSuchElementException("Alumno no encontrado"));
  var vigentes=inscripciones.findByAlumnoIdAndPeriodoVigenteTrue(alumnoId);
  if(vigentes.size()!=1 || !vigentes.getFirst().permiteConstancia())
   throw new IllegalStateException("Se requiere una inscripción activa en un único periodo vigente y alumno activo");
  var i=vigentes.getFirst(); var a=i.getAlumno();
  return new InscripcionConfirmada(a.getId(),i.getId(),a.getMatricula(),a.getNombreCompleto(),
    a.getCarrera(),i.getSemestre(),i.getPeriodo().getClave());
 }
}
