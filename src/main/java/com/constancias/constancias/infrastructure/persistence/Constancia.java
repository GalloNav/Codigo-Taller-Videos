package com.constancias.constancias.infrastructure.persistence;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

/**
 * {@code alumnoId} e {@code inscripcionId} son referencias lógicas al módulo de alumnos, sin FK.
 * Las columnas de {@code matricula} a {@code periodoClave} copian los datos del alumno al momento de emitir.
 */
@Entity
@Table(name = "constancias",
		indexes = @Index(name = "ix_constancias_alumno_emitida", columnList = "alumno_id, emitida_en"))
public class Constancia {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@Column(name = "folio", nullable = false, unique = true)
	private String folio;

	@Column(name = "alumno_id", nullable = false)
	private UUID alumnoId;

	@Column(name = "inscripcion_id", nullable = false)
	private UUID inscripcionId;

	@Column(name = "matricula", nullable = false)
	private String matricula;

	@Column(name = "nombre_completo", nullable = false)
	private String nombreCompleto;

	@Column(name = "carrera", nullable = false)
	private String carrera;

	@Column(name = "semestre", nullable = false)
	private short semestre;

	@Column(name = "periodo_clave", nullable = false)
	private String periodoClave;

	@Column(name = "estado", nullable = false)
	private String estado;

	@Column(name = "emitida_en", nullable = false)
	private Instant emitidaEn;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected Constancia() {
	}

	public Constancia(String folio, UUID alumnoId, UUID inscripcionId, String matricula, String nombreCompleto,
			String carrera, short semestre, String periodoClave, String estado, Instant emitidaEn) {
		this.folio = folio;
		this.alumnoId = alumnoId;
		this.inscripcionId = inscripcionId;
		this.matricula = matricula;
		this.nombreCompleto = nombreCompleto;
		this.carrera = carrera;
		this.semestre = semestre;
		this.periodoClave = periodoClave;
		this.estado = estado;
		this.emitidaEn = emitidaEn;
	}

	public UUID getId() {
		return id;
	}

	public String getFolio() {
		return folio;
	}

	public UUID getAlumnoId() {
		return alumnoId;
	}

	public UUID getInscripcionId() {
		return inscripcionId;
	}

	public String getMatricula() {
		return matricula;
	}

	public String getNombreCompleto() {
		return nombreCompleto;
	}

	public String getCarrera() {
		return carrera;
	}

	public short getSemestre() {
		return semestre;
	}

	public String getPeriodoClave() {
		return periodoClave;
	}

	public String getEstado() {
		return estado;
	}

	public Instant getEmitidaEn() {
		return emitidaEn;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
