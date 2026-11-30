package com.constancias.constancias;
import com.constancias.alumnos.api.*;
import com.constancias.constancias.application.EmisionService;
import com.constancias.constancias.infrastructure.persistence.*;
import com.constancias.notificaciones.api.Notificador;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class EmisionServiceTest {
 record Aviso(UUID alumnoId,String folio,Instant emitidaEn) {}
 static class NotificadorFalso implements Notificador {
  final List<Aviso> avisos=new ArrayList<>();
  public void avisar(UUID id,String folio,Instant cuando){avisos.add(new Aviso(id,folio,cuando));}
 }
 private final ConsultaAlumnos alumnos=mock(ConsultaAlumnos.class);
 private final ConstanciaRepository repo=mock(ConstanciaRepository.class);
 private final NotificadorFalso falso=new NotificadorFalso();
 private final EmisionService servicio=new EmisionService(alumnos,repo,falso);
 private final UUID id=UUID.fromString("00000000-0000-0000-0000-000000000001");
 @BeforeEach void preparar(){when(alumnos.confirmar(id)).thenReturn(new InscripcionConfirmada(id,
  UUID.randomUUID(),"2026001","Ana Ejemplo","Sistemas",(short)3,"2026-2"));
  when(repo.saveAndFlush(any(Constancia.class))).thenAnswer(i->i.getArgument(0));}
 @Test void guardaInstantaneaYAvisaUnaVez(){
  var c=servicio.generar(id);
  verify(repo).saveAndFlush(c);
  assertAll(()->assertEquals(id,c.getAlumnoId()),()->assertEquals("2026001",c.getMatricula()),
   ()->assertEquals("Ana Ejemplo",c.getNombreCompleto()),()->assertEquals("Sistemas",c.getCarrera()),
   ()->assertEquals(3,c.getSemestre()),()->assertEquals("2026-2",c.getPeriodoClave()),
   ()->assertEquals("EMITIDA",c.getEstado()),()->assertNotNull(c.getInscripcionId()),
   ()->assertEquals(List.of(new Aviso(id,c.getFolio(),c.getEmitidaEn())),falso.avisos));
 }
 @Test void inelegibleNoGuardaNiAvisa(){when(alumnos.confirmar(id)).thenThrow(new IllegalStateException());
  assertThrows(IllegalStateException.class,()->servicio.generar(id));verifyNoInteractions(repo);assertTrue(falso.avisos.isEmpty());}
 @Test void errorPersistenciaNoAvisa(){when(repo.saveAndFlush(any())).thenThrow(new IllegalStateException("BD"));
  assertThrows(IllegalStateException.class,()->servicio.generar(id));assertTrue(falso.avisos.isEmpty());}
 @Test void emisionesDistintasTienenFoliosDistintos(){assertNotEquals(servicio.generar(id).getFolio(),servicio.generar(id).getFolio());}
}
