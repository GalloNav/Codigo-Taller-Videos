package com.constancias.notificaciones.api;
import java.time.Instant;
import java.util.UUID;

/**
 * Define el contrato para avisar que se emitió una constancia.
 */
public interface Notificador {

 /**
  * Notifica la emisión de una constancia identificada para un alumno.
  *
  * @param alumnoId identificador del alumno destinatario
  * @param folio folio de la constancia emitida
  * @param emitidaEn instante en que se emitió la constancia
  */
 void avisar(UUID alumnoId, String folio, Instant emitidaEn);
}
