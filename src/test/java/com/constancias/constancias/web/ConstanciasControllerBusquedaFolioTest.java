package com.constancias.constancias.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.constancias.alumnos.api.ConsultaAlumnos;
import com.constancias.constancias.api.ConstanciaEmitida;
import com.constancias.constancias.application.EmisionService;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas del endpoint HTTP que busca una constancia emitida por su folio.
 */
@WebMvcTest(ConstanciasController.class)
class ConstanciasControllerBusquedaFolioTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ConsultaAlumnos alumnos;

	@MockitoBean
	private EmisionService emisionService;

	@Test
	void buscarPorFolioExistenteRespondeOkConDtoPublico() throws Exception {
		when(emisionService.buscarPorFolio("CONST-2026-000001")).thenReturn(Optional.of(new ConstanciaEmitida(
				"CONST-2026-000001", UUID.fromString("00000000-0000-0000-0000-000000000001"), "2026001",
				"Ana Ejemplo", "Sistemas", (short) 3, "2026-2", "EMITIDA", Instant.EPOCH)));

		mockMvc.perform(get("/api/constancias/{folio}", "CONST-2026-000001"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.folio").value("CONST-2026-000001"))
				.andExpect(jsonPath("$.matricula").value("2026001"))
				.andExpect(jsonPath("$.periodoClave").value("2026-2"))
				.andExpect(jsonPath("$.estado").value("EMITIDA"));
	}

	@Test
	void buscarPorFolioInexistenteRespondeNoEncontradoConMensaje() throws Exception {
		when(emisionService.buscarPorFolio("CONST-2026-999999")).thenReturn(Optional.empty());

		mockMvc.perform(get("/api/constancias/{folio}", "CONST-2026-999999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value("Constancia no encontrada: CONST-2026-999999"));

		verify(emisionService).buscarPorFolio("CONST-2026-999999");
	}

	@Test
	void buscarPorFolioExponeUnDtoPublicoDelModulo() throws Exception {
		assertEquals(ConstanciaEmitida.class,
				ConstanciasController.class.getMethod("buscarPorFolio", String.class).getReturnType());
	}
}
