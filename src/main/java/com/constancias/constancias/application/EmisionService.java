package com.constancias.constancias.application;
import com.constancias.alumnos.api.ConsultaAlumnos;
import com.constancias.alumnos.api.InscripcionConfirmada;
import com.constancias.constancias.infrastructure.persistence.*;
import com.constancias.notificaciones.api.Notificador;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class EmisionService {
 private final ConsultaAlumnos alumnos;
 private final ConstanciaRepository constancias;
 private final Notificador notificador;
 public EmisionService(ConsultaAlumnos alumnos, ConstanciaRepository constancias, Notificador notificador) {
  this.alumnos=alumnos;this.constancias=constancias;this.notificador=notificador;
 }
 @Transactional
 public Constancia generar(UUID alumnoId) {
  var datosConfirmados=alumnos.confirmar(alumnoId);
  var constanciaGuardada=constancias.saveAndFlush(crearInstantanea(datosConfirmados));
  notificador.avisar(constanciaGuardada.getAlumnoId(),constanciaGuardada.getFolio(),constanciaGuardada.getEmitidaEn());
  return constanciaGuardada;
 }
 private Constancia crearInstantanea(InscripcionConfirmada datos) {
  return new Constancia("CONST-"+UUID.randomUUID(),datos.alumnoId(),datos.inscripcionId(),
   datos.matricula(),datos.nombreCompleto(),datos.carrera(),datos.semestre(),datos.periodoClave(),"EMITIDA",Instant.now());
 }
}
