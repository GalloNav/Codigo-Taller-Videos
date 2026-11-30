package com.constancias.notificaciones.api;
import java.time.Instant;
import java.util.UUID;
public interface Notificador {
 void avisar(UUID alumnoId, String folio, Instant emitidaEn);
}
