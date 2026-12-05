package com.constancias.constancias;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.constancias.alumnos.api.ConsultaAlumnos;
import com.constancias.alumnos.api.InscripcionConfirmada;
import com.constancias.constancias.api.ConstanciaEmitida;
import com.constancias.constancias.application.EmisionService;
import com.constancias.constancias.infrastructure.persistence.Constancia;
import com.constancias.constancias.infrastructure.persistence.ConstanciaRepository;
import com.constancias.constancias.infrastructure.persistence.Folio;
import com.constancias.constancias.infrastructure.persistence.FolioRepository;
import com.constancias.notificaciones.api.Notificador;
import java.time.Instant;
import java.time.Year;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * Casos de {@link EmisionService} que no cubren las demás pruebas: consulta por alumno,
 * errores de entrada al generar, formato del folio con y sin repositorio de folios,
 * instantánea guardada y fallos de notificación.
 */
class EmisionServiceCasosFaltantesTest {
	private final ConsultaAlumnos alumnos = mock(ConsultaAlumnos.class);
	private final ConstanciaRepository repo = mock(ConstanciaRepository.class);
	private final Notificador notificador = mock(Notificador.class);
	private final UUID alumnoId = UUID.fromString("00000000-0000-0000-0000-000000000001");

	private InscripcionConfirmada inscripcion() {
		return new InscripcionConfirmada(alumnoId, UUID.fromString("00000000-0000-0000-0000-000000000002"),
				"2026001", "Ana Ejemplo", "Sistemas", (short) 3, "2026-2");
	}

	private Constancia constancia(String folio, Instant emitidaEn, short semestre, String periodo) {
		return new Constancia(folio, alumnoId, UUID.randomUUID(), "2026001", "Ana Ejemplo", "Sistemas", semestre,
				periodo, "EMITIDA", emitidaEn);
	}

	@Nested
	class ConsultarPorAlumno {
		private final EmisionService servicio = new EmisionService(alumnos, repo, notificador);

		@Test
		void convierteLasConstanciasConservandoElOrdenDelRepositorio() {
			var reciente = Instant.parse("2026-08-01T10:00:00Z");
			var antigua = Instant.parse("2026-02-01T10:00:00Z");
			when(repo.findByAlumnoIdOrderByEmitidaEnDesc(alumnoId)).thenReturn(List.of(
					constancia("CONST-2026-000002", reciente, (short) 4, "2026-2"),
					constancia("CONST-2026-000001", antigua, (short) 3, "2026-1")));

			var resultado = servicio.consultarPorAlumno(alumnoId);

			assertEquals(List.of(
					new ConstanciaEmitida("CONST-2026-000002", alumnoId, "2026001", "Ana Ejemplo", "Sistemas",
							(short) 4, "2026-2", "EMITIDA", reciente),
					new ConstanciaEmitida("CONST-2026-000001", alumnoId, "2026001", "Ana Ejemplo", "Sistemas",
							(short) 3, "2026-1", "EMITIDA", antigua)), resultado);
		}

		@Test
		void devuelveListaVaciaSiElAlumnoNoTieneConstancias() {
			when(repo.findByAlumnoIdOrderByEmitidaEnDesc(alumnoId)).thenReturn(List.of());

			assertTrue(servicio.consultarPorAlumno(alumnoId).isEmpty());
		}

		@Test
		void consultarNoConfirmaInscripcionNiNotifica() {
			when(repo.findByAlumnoIdOrderByEmitidaEnDesc(alumnoId)).thenReturn(List.of());

			servicio.consultarPorAlumno(alumnoId);

			verifyNoInteractions(alumnos, notificador);
		}
	}

	@Nested
	class GenerarConErrores {
		private final EmisionService servicio = new EmisionService(alumnos, repo, notificador);

		@Test
		void alumnoInexistenteNoGuardaNiAvisa() {
			when(alumnos.confirmar(alumnoId)).thenThrow(new NoSuchElementException("Alumno no encontrado"));

			assertThrows(NoSuchElementException.class, () -> servicio.generar(alumnoId));
			verifyNoInteractions(repo, notificador);
		}

		@Test
		void alumnoNuloLanzaNullPointerSinGuardarNiAvisar() {
			assertThrows(NullPointerException.class, () -> servicio.generar(null));
			verify(repo, never()).saveAndFlush(any());
			verifyNoInteractions(notificador);
		}
	}

	@Nested
	class FormatoDelFolio {
		private final short anio = (short) Year.now().getValue();

		@Test
		void sinRepositorioDeFoliosUsaPrefijoConUuid() {
			var servicio = new EmisionService(alumnos, repo, notificador);
			when(alumnos.confirmar(alumnoId)).thenReturn(inscripcion());
			when(repo.saveAndFlush(any(Constancia.class))).thenAnswer(i -> i.getArgument(0));

			var folio = servicio.generar(alumnoId).getFolio();

			assertTrue(folio.startsWith("CONST-"), folio);
			assertDoesNotThrow(() -> UUID.fromString(folio.substring("CONST-".length())));
		}

		@Test
		void continuaElConsecutivoDelAnioExistente() {
			var folios = mock(FolioRepository.class);
			var servicio = new EmisionService(alumnos, repo, notificador, folios);
			when(alumnos.confirmar(alumnoId)).thenReturn(inscripcion());
			when(repo.saveAndFlush(any(Constancia.class))).thenAnswer(i -> i.getArgument(0));
			var folioDelAnio = new Folio(anio, 41);
			when(folios.findByAnioForUpdate(anio)).thenReturn(Optional.of(folioDelAnio));

			var constancia = servicio.generar(alumnoId);

			assertAll(
					() -> assertEquals("CONST-%04d-000042".formatted(anio), constancia.getFolio()),
					() -> assertEquals(42, folioDelAnio.getUltimoNumero()),
					() -> verify(folios, never()).saveAndFlush(any()),
					() -> verify(notificador).avisar(alumnoId, constancia.getFolio(), constancia.getEmitidaEn()));
		}

		@Test
		void primerFolioDelAnioCreaElContadorYEmpiezaEnUno() {
			var folios = mock(FolioRepository.class);
			var servicio = new EmisionService(alumnos, repo, notificador, folios);
			when(alumnos.confirmar(alumnoId)).thenReturn(inscripcion());
			when(repo.saveAndFlush(any(Constancia.class))).thenAnswer(i -> i.getArgument(0));
			when(folios.findByAnioForUpdate(anio)).thenReturn(Optional.empty());
			when(folios.saveAndFlush(any(Folio.class))).thenAnswer(i -> i.getArgument(0));
			var contador = ArgumentCaptor.forClass(Folio.class);

			var constancia = servicio.generar(alumnoId);

			verify(folios).saveAndFlush(contador.capture());
			assertAll(
					() -> assertEquals("CONST-%04d-000001".formatted(anio), constancia.getFolio()),
					() -> assertEquals(anio, contador.getValue().getAnio()),
					() -> assertEquals(1, contador.getValue().getUltimoNumero()));
		}

		@Test
		void elConsecutivoSeRellenaConCerosHastaSeisDigitos() {
			var folios = mock(FolioRepository.class);
			var servicio = new EmisionService(alumnos, repo, notificador, folios);
			when(alumnos.confirmar(alumnoId)).thenReturn(inscripcion());
			when(repo.saveAndFlush(any(Constancia.class))).thenAnswer(i -> i.getArgument(0));
			when(folios.findByAnioForUpdate(anio)).thenReturn(Optional.of(new Folio(anio, 999998)));

			assertEquals("CONST-%04d-999999".formatted(anio), servicio.generar(alumnoId).getFolio());
		}
	}

	@Nested
	class InstantaneaYNotificacion {
		private final EmisionService servicio = new EmisionService(alumnos, repo, notificador);

		@Test
		void copiaLaInscripcionYFechaLaEmisionAlMomentoDeGenerar() {
			when(alumnos.confirmar(alumnoId)).thenReturn(inscripcion());
			when(repo.saveAndFlush(any(Constancia.class))).thenAnswer(i -> i.getArgument(0));
			var antes = Instant.now();

			var constancia = servicio.generar(alumnoId);

			var despues = Instant.now();
			assertAll(
					() -> assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000002"),
							constancia.getInscripcionId()),
					() -> assertFalse(constancia.getEmitidaEn().isBefore(antes), constancia.getEmitidaEn()::toString),
					() -> assertFalse(constancia.getEmitidaEn().isAfter(despues), constancia.getEmitidaEn()::toString));
		}

		@Test
		void devuelveYNotificaLaConstanciaQueRegresaElRepositorio() {
			when(alumnos.confirmar(alumnoId)).thenReturn(inscripcion());
			var emitidaEnGuardada = Instant.parse("2026-03-01T10:00:00Z");
			var guardada = constancia("CONST-2026-000007", emitidaEnGuardada, (short) 3, "2026-2");
			when(repo.saveAndFlush(any(Constancia.class))).thenReturn(guardada);

			var resultado = servicio.generar(alumnoId);

			assertSame(guardada, resultado);
			verify(notificador).avisar(alumnoId, "CONST-2026-000007", emitidaEnGuardada);
		}

		@Test
		void siFallaLaNotificacionSePropagaElError() {
			when(alumnos.confirmar(alumnoId)).thenReturn(inscripcion());
			when(repo.saveAndFlush(any(Constancia.class))).thenAnswer(i -> i.getArgument(0));
			doThrow(new IllegalStateException("Canal caído")).when(notificador).avisar(any(), any(), any());

			var error = assertThrows(IllegalStateException.class, () -> servicio.generar(alumnoId));
			assertEquals("Canal caído", error.getMessage());
		}
	}
}
