package com.constancias.constancias.web;

import com.constancias.alumnos.api.AlumnoResumen;
import com.constancias.alumnos.api.ConsultaAlumnos;
import com.constancias.alumnos.api.InscripcionConfirmada;
import com.constancias.constancias.api.ConstanciaEmitida;
import com.constancias.constancias.application.EmisionService;
import com.constancias.constancias.infrastructure.persistence.Constancia;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone los endpoints HTTP para buscar alumnos y gestionar sus constancias.
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Constancias", description = "Operaciones de consulta, confirmación y emisión de constancias.")
public class ConstanciasController {

	private final ConsultaAlumnos alumnos;
	private final EmisionService emision;

	/**
	 * Crea el controlador con los servicios de consulta y emisión.
	 *
	 * @param alumnos servicio de búsqueda y confirmación de alumnos
	 * @param emision servicio de emisión y consulta de constancias
	 */
	public ConstanciasController(ConsultaAlumnos alumnos, EmisionService emision) {
		this.alumnos = alumnos;
		this.emision = emision;
	}

	/**
	 * Busca alumnos cuya matrícula contiene el texto indicado.
	 *
	 * @param id fragmento de matrícula utilizado en la búsqueda
	 * @return alumnos coincidentes; puede ser una lista vacía
	 */
	@GetMapping("/alumnos")
	@Operation(summary = "Buscar alumnos", description = "Busca alumnos por coincidencia con su matrícula.")
	@ApiResponse(responseCode = "200", description = "Alumnos encontrados; puede ser una lista vacía.")
	public List<AlumnoResumen> buscar(@RequestParam String id) {
		return alumnos.buscar(id);
	}

	/**
	 * Confirma los datos de inscripción del alumno para determinar si puede obtener una constancia.
	 *
	 * @param id identificador UUID del alumno
	 * @return datos confirmados del alumno y su inscripción
	 * @throws NoSuchElementException si no se encontró al alumno
	 * @throws IllegalStateException si su inscripción no permite emitir una constancia
	 */
	@GetMapping("/alumnos/{id}/confirmacion")
	@Operation(summary = "Confirmar inscripción", description = "Consulta si el alumno tiene una inscripción vigente que permite emitir una constancia.")
	@ApiResponse(responseCode = "200", description = "Inscripción confirmada.")
	@ApiResponse(responseCode = "400", description = "El identificador del alumno no tiene un formato UUID válido.")
	@ApiResponse(responseCode = "404", description = "No se encontró al alumno.")
	@ApiResponse(responseCode = "409", description = "El alumno no tiene una inscripción vigente válida para emitir una constancia.")
	public InscripcionConfirmada confirmar(@PathVariable UUID id) {
		return alumnos.confirmar(id);
	}

	/**
	 * Emite una constancia para el alumno y responde con estado HTTP 201.
	 *
	 * @param id identificador UUID del alumno
	 * @return respuesta con la constancia emitida
	 * @throws NoSuchElementException si no se encontró al alumno
	 * @throws IllegalStateException si su inscripción no permite emitir una constancia
	 */
	@PostMapping("/alumnos/{id}/constancias")
	@Operation(summary = "Emitir constancia", description = "Emite una constancia para el alumno y devuelve sus datos.")
	@ApiResponse(responseCode = "201", description = "Constancia emitida.")
	@ApiResponse(responseCode = "404", description = "No se encontró al alumno.")
	@ApiResponse(responseCode = "409", description = "El alumno no tiene una inscripción vigente válida para emitir una constancia.")
	public ResponseEntity<ConstanciaEmitida> generar(@PathVariable UUID id) {
		return ResponseEntity.status(HttpStatus.CREATED).body(convertir(emision.generar(id)));
	}

	/**
	 * Consulta las constancias emitidas para el alumno.
	 *
	 * @param id identificador UUID del alumno
	 * @return constancias del alumno; puede ser una lista vacía
	 */
	@GetMapping("/alumnos/{id}/constancias")
	@Operation(summary = "Consultar constancias", description = "Obtiene las constancias emitidas para un alumno.")
	@ApiResponse(responseCode = "200", description = "Constancias del alumno; puede ser una lista vacía.")
	public List<ConstanciaEmitida> consultar(@PathVariable UUID id) {
		return emision.consultarPorAlumno(id);
	}

	/**
	 * Busca una constancia emitida a partir de su folio.
	 *
	 * @param folio folio de la constancia
	 * @return constancia emitida con ese folio
	 * @throws NoSuchElementException si no existe una constancia con ese folio
	 */
	@GetMapping("/constancias/{folio}")
	@Operation(summary = "Buscar constancia por folio", description = "Obtiene una constancia emitida a partir de su folio.")
	@ApiResponse(responseCode = "200", description = "Constancia encontrada.")
	@ApiResponse(responseCode = "404", description = "No existe una constancia con ese folio.")
	public ConstanciaEmitida buscarPorFolio(@PathVariable String folio) {
		return emision.buscarPorFolio(folio)
				.orElseThrow(() -> new NoSuchElementException("Constancia no encontrada: " + folio));
	}

	private ConstanciaEmitida convertir(Constancia constancia) {
		return new ConstanciaEmitida(constancia.getFolio(), constancia.getAlumnoId(), constancia.getMatricula(),
				constancia.getNombreCompleto(), constancia.getCarrera(), constancia.getSemestre(),
				constancia.getPeriodoClave(), constancia.getEstado(), constancia.getEmitidaEn());
	}

	/**
	 * Convierte la ausencia de un elemento en una respuesta HTTP 404.
	 *
	 * @param e excepción que contiene el mensaje del error
	 * @return cuerpo de respuesta con el mensaje asociado a la clave {@code error}
	 */
	@ResponseStatus(HttpStatus.NOT_FOUND)
	@ExceptionHandler(NoSuchElementException.class)
	public Map<String, String> ausente(NoSuchElementException e) {
		return Map.of("error", e.getMessage());
	}

	/**
	 * Convierte un estado no válido en una respuesta HTTP 409.
	 *
	 * @param e excepción que contiene el mensaje del error
	 * @return cuerpo de respuesta con el mensaje asociado a la clave {@code error}
	 */
	@ResponseStatus(HttpStatus.CONFLICT)
	@ExceptionHandler(IllegalStateException.class)
	public Map<String, String> invalida(IllegalStateException e) {
		return Map.of("error", e.getMessage());
	}
}
