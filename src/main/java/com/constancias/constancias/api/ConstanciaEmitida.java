package com.constancias.constancias.api;

import java.time.Instant;
import java.util.UUID;

/**
 * Representa los datos de una constancia emitida que se devuelve a los clientes.
 *
 * @param folio folio único de la constancia
 * @param alumnoId identificador del alumno titular
 * @param matricula matrícula del alumno
 * @param nombreCompleto nombre completo del alumno
 * @param carrera carrera académica del alumno
 * @param semestre semestre registrado en la constancia
 * @param periodoClave clave del periodo de la constancia
 * @param estado estado actual de la constancia
 * @param emitidaEn instante en que se emitió la constancia
 */
public record ConstanciaEmitida(
		String folio,
		UUID alumnoId,
		String matricula,
		String nombreCompleto,
		String carrera,
		short semestre,
		String periodoClave,
		String estado,
		Instant emitidaEn) {
}
