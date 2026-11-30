package com.constancias.notificaciones.infrastructure.logging;
import com.constancias.notificaciones.api.Notificador;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
@Component
public class NotificadorLog implements Notificador {
 private static final Logger LOG=LoggerFactory.getLogger(NotificadorLog.class);
 public void avisar(UUID alumnoId,String folio,Instant emitidaEn){
  LOG.info("Constancia lista: alumno={}, folio={}, emitidaEn={}",alumnoId,folio,emitidaEn);
 }
}
