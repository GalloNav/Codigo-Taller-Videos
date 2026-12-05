package com.constancias.constancias;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.constancias.alumnos.api.ConsultaAlumnos;
import com.constancias.constancias.api.ConstanciaEmitida;
import com.constancias.constancias.application.EmisionService;
import com.constancias.constancias.infrastructure.persistence.Constancia;
import com.constancias.constancias.infrastructure.persistence.ConstanciaRepository;
import com.constancias.notificaciones.api.Notificador;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class EmisionServiceBusquedaFolioTest {
	private final ConstanciaRepository repo = mock(ConstanciaRepository.class);
	private final EmisionService servicio =
			new EmisionService(mock(ConsultaAlumnos.class), repo, mock(Notificador.class));

	@Test
	void devuelveLaConstanciaDelFolio() {
		var alumnoId = UUID.randomUUID();
		var emitidaEn = Instant.parse("2026-03-01T10:00:00Z");
		when(repo.findByFolio("CONST-2026-000001")).thenReturn(Optional.of(new Constancia("CONST-2026-000001",
				alumnoId, UUID.randomUUID(), "2026001", "Ana Ejemplo", "Sistemas", (short) 3, "2026-2", "EMITIDA",
				emitidaEn)));

		var resultado = servicio.buscarPorFolio("CONST-2026-000001");

		assertEquals(Optional.of(new ConstanciaEmitida("CONST-2026-000001", alumnoId, "2026001", "Ana Ejemplo",
				"Sistemas", (short) 3, "2026-2", "EMITIDA", emitidaEn)), resultado);
	}

	@Test
	void devuelveVacioSiNoExisteElFolio() {
		when(repo.findByFolio("CONST-2026-999999")).thenReturn(Optional.empty());

		assertTrue(servicio.buscarPorFolio("CONST-2026-999999").isEmpty());
	}

	@Test
	void rechazaFolioNulo() {
		assertThrows(NullPointerException.class, () -> servicio.buscarPorFolio(null));
		verifyNoInteractions(repo);
	}
}
