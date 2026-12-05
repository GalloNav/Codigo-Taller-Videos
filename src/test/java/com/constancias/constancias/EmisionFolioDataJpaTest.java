package com.constancias.constancias;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.constancias.alumnos.api.ConsultaAlumnos;
import com.constancias.alumnos.api.InscripcionConfirmada;
import com.constancias.constancias.application.EmisionService;
import com.constancias.constancias.infrastructure.persistence.Folio;
import com.constancias.constancias.infrastructure.persistence.FolioRepository;
import com.constancias.notificaciones.api.Notificador;
import java.time.Year;
import java.util.UUID;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@DataJpaTest
@Import(EmisionService.class)
class EmisionFolioDataJpaTest {

	private final short anio = (short) Year.now().getValue();
	private final UUID alumnoId = UUID.fromString("00000000-0000-0000-0000-000000000001");

	@Autowired
	private EmisionService emisionService;

	@Autowired
	private FolioRepository folioRepository;

	@MockitoBean
	private ConsultaAlumnos alumnos;

	@MockitoBean
	private Notificador notificador;

	@BeforeEach
	void prepararAlumno() {
		when(alumnos.confirmar(alumnoId)).thenReturn(new InscripcionConfirmada(alumnoId,
				UUID.fromString("00000000-0000-0000-0000-000000000002"),
				"2026001", "Ana Ejemplo", "Sistemas", (short) 3, "2026-2"));
	}

	@Test
	void primerFolioDelAnioEsUno() {
		var constancia = emisionService.generar(alumnoId);
		var folioEsperado = "CONST-%04d-000001".formatted(anio);

		assertAll(
				() -> assertEquals(folioEsperado, constancia.getFolio()),
				() -> assertEquals(1, folioRepository.findById(anio).map(Folio::getUltimoNumero).orElse(0)));
	}

	@Test
	void siguienteFolioDelAnioEsDos() {
		emisionService.generar(alumnoId);
		var constancia = emisionService.generar(alumnoId);
		var folioEsperado = "CONST-%04d-000002".formatted(anio);

		assertAll(
				() -> assertEquals(folioEsperado, constancia.getFolio()),
				() -> assertEquals(2, folioRepository.findById(anio).map(Folio::getUltimoNumero).orElse(0)));
	}
}
