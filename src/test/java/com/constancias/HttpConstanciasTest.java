package com.constancias;
import com.constancias.alumnos.api.*;
import com.constancias.constancias.application.EmisionService;
import com.constancias.constancias.web.ConstanciasController;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
class HttpConstanciasTest {
 ConsultaAlumnos alumnos;EmisionService servicio;MockMvc mvc;
 @BeforeEach void preparar(){alumnos=mock(ConsultaAlumnos.class);servicio=mock(EmisionService.class);
  mvc=MockMvcBuilders.standaloneSetup(new ConstanciasController(alumnos,servicio)).build();}
 @Test void busquedaHttp() throws Exception {when(alumnos.buscar("2026")).thenReturn(List.of());mvc.perform(get("/api/alumnos").param("id","2026")).andExpect(status().isOk()).andExpect(content().json("[]"));}
 @Test void alumnoNoExisteHttp() throws Exception {var id=UUID.randomUUID();when(alumnos.confirmar(id)).thenThrow(new NoSuchElementException("Alumno no encontrado"));
  mvc.perform(get("/api/alumnos/"+id+"/confirmacion")).andExpect(status().isNotFound());}
 @Test void emisionInvalidaHttp() throws Exception {var id=UUID.randomUUID();when(servicio.generar(id)).thenThrow(new IllegalStateException("No elegible"));
  mvc.perform(post("/api/alumnos/"+id+"/constancias")).andExpect(status().isConflict());}
 @Test void identificadorMalformadoHttp() throws Exception {mvc.perform(get("/api/alumnos/invalido/confirmacion")).andExpect(status().isBadRequest());verifyNoInteractions(alumnos);}
}
