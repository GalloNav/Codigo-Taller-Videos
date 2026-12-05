package com.constancias;
import com.constancias.alumnos.api.*;
import com.constancias.alumnos.infrastructure.persistence.*;
import com.constancias.constancias.application.EmisionService;
import com.constancias.constancias.infrastructure.persistence.ConstanciaRepository;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@Transactional
class FlujoConstanciasTest {
 @Autowired AlumnoRepository alumnos;
 @Autowired InscripcionRepository inscripciones;
 @Autowired PeriodoRepository periodos;
 @Autowired ConsultaAlumnos consulta;
 @Autowired EmisionService emision;
 @Autowired ConstanciaRepository constancias;
 Alumno ana;
 @BeforeEach void datos(){ana=alumnos.saveAndFlush(new Alumno("2026001","Ana Ejemplo","ana@example.test","Sistemas",true));
  alumnos.saveAndFlush(new Alumno("2026002","Luis Ejemplo","luis@example.test","Sistemas",true));}
 private void inscribir(String clave,boolean vigente,String estatus){var p=periodos.saveAndFlush(new Periodo(clave,
  LocalDate.of(2026,8,1),LocalDate.of(2026,12,31),vigente));inscripciones.saveAndFlush(new Inscripcion(ana,p,(short)3,estatus));}
 @Test void busquedaParcialOrdenada(){assertEquals(List.of("2026001","2026002"),consulta.buscar(" 2026 ").stream().map(AlumnoResumen::matricula).toList());}
 @Test void busquedaVaciaNoExponeListado(){assertTrue(consulta.buscar(" ").isEmpty());assertTrue(consulta.buscar(null).isEmpty());}
 @Test void busquedaSinCoincidencia(){assertTrue(consulta.buscar("999").isEmpty());}
 @Test void confirmaDatosDeSeleccion(){inscribir("2026-2",true,"ACTIVA");var c=consulta.confirmar(ana.getId());
  assertAll(()->assertEquals(ana.getId(),c.alumnoId()),()->assertEquals("2026001",c.matricula()),
   ()->assertEquals(3,c.semestre()),()->assertEquals("2026-2",c.periodoClave()));}
 @Test void sinInscripcionRechaza(){assertThrows(IllegalStateException.class,()->consulta.confirmar(ana.getId()));}
 @Test void alumnoDesconocidoRechaza(){assertThrows(NoSuchElementException.class,()->consulta.confirmar(UUID.randomUUID()));}
 @Test void periodoAmbiguoRechaza(){inscribir("2026-1",true,"ACTIVA");inscribir("2026-2",true,"ACTIVA");
  assertThrows(IllegalStateException.class,()->consulta.confirmar(ana.getId()));}
 @Test void emiteYPersisteInstantanea(){inscribir("2026-2",true,"ACTIVA");var c=emision.generar(ana.getId());
  var guardada=constancias.findById(c.getId()).orElseThrow();assertEquals("Ana Ejemplo",guardada.getNombreCompleto());assertEquals("EMITIDA",guardada.getEstado());}
 @Test void bajaNoEmite(){inscribir("2026-2",true,"BAJA");assertThrows(IllegalStateException.class,()->emision.generar(ana.getId()));assertEquals(0,constancias.count());}
 @Test void historicaNoEmite(){inscribir("2026-1",false,"ACTIVA");assertThrows(IllegalStateException.class,()->emision.generar(ana.getId()));assertEquals(0,constancias.count());}
}
