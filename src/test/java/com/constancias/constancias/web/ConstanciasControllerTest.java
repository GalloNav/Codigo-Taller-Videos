package com.constancias.constancias.web;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.constancias.alumnos.api.ConsultaAlumnos;
import com.constancias.constancias.api.ConstanciaEmitida;
import com.constancias.constancias.application.EmisionService;
import com.constancias.constancias.infrastructure.persistence.Constancia;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ConstanciasController.class)
class ConstanciasControllerTest {

	private static final UUID ALUMNO_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ConsultaAlumnos alumnos;

	@MockitoBean
	private EmisionService emisionService;

	@Test
	void emitirConstanciaRespondeCreadoConDtoPublico() throws Exception {
		when(emisionService.generar(ALUMNO_ID)).thenReturn(new Constancia("CONST-2026-000001", ALUMNO_ID,
				UUID.fromString("00000000-0000-0000-0000-000000000002"),
				"2026001", "Ana Ejemplo", "Sistemas", (short) 3, "2026-2", "EMITIDA", Instant.EPOCH));

		mockMvc.perform(post("/api/alumnos/{id}/constancias", ALUMNO_ID))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.folio").value("CONST-2026-000001"))
				.andExpect(jsonPath("$.matricula").value("2026001"))
				.andExpect(jsonPath("$.periodoClave").value("2026-2"));
	}

	@Test
	void emitirConstanciaExponeUnDtoPublicoDelModulo() throws Exception {
		Type returnType = ConstanciasController.class.getMethod("generar", UUID.class).getGenericReturnType();
		if (returnType instanceof ParameterizedType parameterizedType
				&& parameterizedType.getRawType() == ResponseEntity.class) {
			returnType = parameterizedType.getActualTypeArguments()[0];
		}
		Class<?> responseDto = (Class<?>) returnType;
		assertAll(
				() -> assertEquals("com.constancias.constancias.api", responseDto.getPackageName()),
				() -> assertTrue(Modifier.isPublic(responseDto.getModifiers())),
				() -> assertFalse(Constancia.class.isAssignableFrom(responseDto)));
	}

	@Test
	void emitirConstanciaInvalidaRespondeConflicto() throws Exception {
		when(emisionService.generar(ALUMNO_ID)).thenThrow(new IllegalStateException("No elegible"));

		mockMvc.perform(post("/api/alumnos/{id}/constancias", ALUMNO_ID))
				.andExpect(status().isConflict());
	}

	@Test
	void consultarConstanciasRespondeListaDelAlumno() throws Exception {
		when(emisionService.consultarPorAlumno(ALUMNO_ID)).thenReturn(List.of(new ConstanciaEmitida(
				"CONST-2026-000001", ALUMNO_ID, "2026001", "Ana Ejemplo", "Sistemas", (short) 3,
				"2026-2", "EMITIDA", Instant.EPOCH)));

		mockMvc.perform(get("/api/alumnos/{id}/constancias", ALUMNO_ID))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].folio").value("CONST-2026-000001"))
				.andExpect(jsonPath("$[0].matricula").value("2026001"))
				.andExpect(jsonPath("$[0].periodoClave").value("2026-2"));
	}
}
