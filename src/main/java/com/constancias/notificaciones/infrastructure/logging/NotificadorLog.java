package com.constancias.notificaciones.infrastructure.logging;
import com.constancias.notificaciones.api.Notificador;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
/**
 * Implementa las notificaciones registrando los datos de emisión en el log de la aplicación.
 */
@Component
public class NotificadorLog implements Notificador {
 private static final Logger LOG=LoggerFactory.getLogger(NotificadorLog.class);

 /**
  * Registra en el log el alumno, el folio y la fecha de emisión de la constancia.
  *
  * @param alumnoId identificador del alumno
  * @param folio folio de la constancia emitida
  * @param emitidaEn instante en que se emitió la constancia
  */
 public void avisar(UUID alumnoId,String folio,Instant emitidaEn){
  LOG.info("Constancia lista: alumno={}, folio={}, emitidaEn={}",alumnoId,folio,emitidaEn);
 }
}
