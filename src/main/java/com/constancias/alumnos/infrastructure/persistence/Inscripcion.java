package com.constancias.alumnos.infrastructure.persistence;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "inscripciones",
		uniqueConstraints = @UniqueConstraint(name = "uk_inscripciones_alumno_periodo", columnNames = { "alumno_id", "periodo_id" }),
		indexes = @Index(name = "ix_inscripciones_periodo", columnList = "periodo_id"))
public class Inscripcion {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "alumno_id", nullable = false)
	private Alumno alumno;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "periodo_id", nullable = false)
	private Periodo periodo;

	@Column(name = "semestre", nullable = false)
	private short semestre;

	@Column(name = "estatus", nullable = false)
	private String estatus;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected Inscripcion() {
	}

	public Inscripcion(Alumno alumno, Periodo periodo, short semestre, String estatus) {
		this.alumno = alumno;
		this.periodo = periodo;
		this.semestre = semestre;
		this.estatus = estatus;
	}

	public UUID getId() {
		return id;
	}

	public Alumno getAlumno() {
		return alumno;
	}

	public Periodo getPeriodo() {
		return periodo;
	}

	public short getSemestre() {
		return semestre;
	}

	public String getEstatus() {
		return estatus;
	}

    /**
     * Comprueba si el alumno está activo, la inscripción tiene estado activa y su periodo está vigente.
     *
     * @return {@code true} si se cumplen las tres condiciones para emitir una constancia;
     *         {@code false} en caso contrario
     */
    public boolean permiteConstancia() {
        return alumno.isActivo() && "ACTIVA".equals(estatus) && periodo.isVigente();
    }

	public Instant getCreatedAt() {
		return createdAt;
	}
}
