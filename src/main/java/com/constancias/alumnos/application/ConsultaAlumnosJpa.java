package com.constancias.alumnos.application;
import com.constancias.alumnos.api.*;
import com.constancias.alumnos.infrastructure.persistence.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@Transactional(readOnly=true)
public class ConsultaAlumnosJpa implements ConsultaAlumnos {
 private final AlumnoRepository alumnos;
 private final InscripcionRepository inscripciones;
 public ConsultaAlumnosJpa(AlumnoRepository alumnos, InscripcionRepository inscripciones) {
  this.alumnos=alumnos; this.inscripciones=inscripciones;
 }
 public List<AlumnoResumen> buscar(String fragmento) {
  if(fragmento==null || fragmento.isBlank()) return List.of();
  return alumnos.findTop20ByMatriculaContainingIgnoreCaseOrderByMatriculaAsc(fragmento.trim())
   .stream().map(a->new AlumnoResumen(a.getId(),a.getMatricula(),a.getNombreCompleto())).toList();
 }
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
