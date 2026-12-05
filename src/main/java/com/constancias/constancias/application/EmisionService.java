package com.constancias.constancias.application;
import com.constancias.alumnos.api.ConsultaAlumnos;
import com.constancias.alumnos.api.InscripcionConfirmada;
import com.constancias.constancias.api.ConstanciaEmitida;
import com.constancias.constancias.infrastructure.persistence.*;
import com.constancias.notificaciones.api.Notificador;
import java.time.Instant;
import java.time.Year;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/**
 * Coordina la emisión y consulta de constancias, incluida su persistencia y notificación.
 */
@Service
public class EmisionService {
 private final ConsultaAlumnos alumnos;
 private final ConstanciaRepository constancias;
 private final Notificador notificador;
 private final FolioRepository folios;

 /**
  * Crea el servicio sin un repositorio de folios secuenciales.
  *
  * @param alumnos servicio que confirma los datos de inscripción del alumno
  * @param constancias repositorio para guardar y consultar constancias
  * @param notificador componente que avisa de la emisión
  */
 public EmisionService(ConsultaAlumnos alumnos, ConstanciaRepository constancias, Notificador notificador) {
  this(alumnos,constancias,notificador,null);
 }

 /**
  * Crea el servicio con las dependencias necesarias para emitir constancias.
  *
  * @param alumnos servicio que confirma los datos de inscripción del alumno
  * @param constancias repositorio para guardar y consultar constancias
  * @param notificador componente que avisa de la emisión
  * @param folios repositorio para generar folios secuenciales, o {@code null} para usar folios aleatorios
  */
 @Autowired
 public EmisionService(ConsultaAlumnos alumnos, ConstanciaRepository constancias, Notificador notificador,
  FolioRepository folios) {
  this.alumnos=alumnos;this.constancias=constancias;this.notificador=notificador;
  this.folios=folios;
 }

 /**
  * Confirma la inscripción, crea y guarda una constancia con una copia de los datos del alumno
  * tal como estaban al momento de emitirla, y notifica su emisión. El folio tiene el formato
  * {@code CONST-AAAA-NNNNNN} y su consecutivo se asigna por año.
  *
  * @param alumnoId identificador del alumno para quien se emitirá la constancia
  * @return constancia persistida con sus datos de emisión
  * @throws NullPointerException si {@code alumnoId} es {@code null}
  * @throws java.util.NoSuchElementException si no existe el alumno
  * @throws IllegalStateException si el alumno no tiene una única inscripción vigente que permita emitir
  */
 @Transactional
 public Constancia generar(UUID alumnoId) {
  var datosConfirmados=alumnos.confirmar(alumnoId);
  var constanciaGuardada=constancias.saveAndFlush(crearInstantanea(datosConfirmados, siguienteFolio()));
  notificador.avisar(constanciaGuardada.getAlumnoId(),constanciaGuardada.getFolio(),constanciaGuardada.getEmitidaEn());
  return constanciaGuardada;
 }

 /**
  * Consulta las constancias de un alumno desde la más reciente hasta la más antigua.
  *
  * @param alumnoId identificador del alumno cuyas constancias se consultan
  * @return lista de constancias emitidas; vacía si no hay ninguna
  */
 @Transactional(readOnly = true)
 public List<ConstanciaEmitida> consultarPorAlumno(UUID alumnoId) {
  return constancias.findByAlumnoIdOrderByEmitidaEnDesc(alumnoId).stream()
   .map(this::convertir)
   .toList();
 }

 /**
  * Busca una constancia emitida por su folio.
  *
  * @param folio folio único de la constancia, por ejemplo {@code CONST-2026-000001}
  * @return la constancia encontrada, o vacío si no existe ninguna con ese folio
  * @throws NullPointerException si {@code folio} es {@code null}
  */
 @Transactional(readOnly = true)
 public Optional<ConstanciaEmitida> buscarPorFolio(String folio) {
  Objects.requireNonNull(folio, "folio");
  return constancias.findByFolio(folio).map(this::convertir);
 }
 private String siguienteFolio() {
  if (folios == null) {
   return "CONST-"+UUID.randomUUID();
  }
  short anio=(short)Year.now().getValue();
  var folio=folios.findByAnioForUpdate(anio)
   .orElseGet(()->folios.saveAndFlush(new Folio(anio,0)));
  return "CONST-%04d-%06d".formatted(anio,folio.incrementarNumero());
 }
 private Constancia crearInstantanea(InscripcionConfirmada datos,String folio) {
  return new Constancia(folio,datos.alumnoId(),datos.inscripcionId(),
   datos.matricula(),datos.nombreCompleto(),datos.carrera(),datos.semestre(),datos.periodoClave(),"EMITIDA",Instant.now());
 }
 private ConstanciaEmitida convertir(Constancia constancia) {
  return new ConstanciaEmitida(constancia.getFolio(), constancia.getAlumnoId(), constancia.getMatricula(),
   constancia.getNombreCompleto(), constancia.getCarrera(), constancia.getSemestre(),
   constancia.getPeriodoClave(), constancia.getEstado(), constancia.getEmitidaEn());
 }
}
