package com.constancias.alumnos.infrastructure.persistence;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * El índice único parcial que impide dos periodos vigentes ({@code WHERE vigente = true})
 * es exclusivo de PostgreSQL y se define al configurar esa base de datos.
 */
@Entity
@Table(name = "periodos", check = @CheckConstraint(name = "ck_periodos_fechas", constraint = "fecha_fin > fecha_inicio"))
public class Periodo {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@Column(name = "clave", nullable = false, unique = true)
	private String clave;

	@Column(name = "fecha_inicio", nullable = false)
	private LocalDate fechaInicio;

	@Column(name = "fecha_fin", nullable = false)
	private LocalDate fechaFin;

	@Column(name = "vigente", nullable = false)
	private boolean vigente;

	protected Periodo() {
	}

	public Periodo(String clave, LocalDate fechaInicio, LocalDate fechaFin, boolean vigente) {
		this.clave = clave;
		this.fechaInicio = fechaInicio;
		this.fechaFin = fechaFin;
		this.vigente = vigente;
	}

	public UUID getId() {
		return id;
	}

	public String getClave() {
		return clave;
	}

	public LocalDate getFechaInicio() {
		return fechaInicio;
	}

	public LocalDate getFechaFin() {
		return fechaFin;
	}

	public boolean isVigente() {
		return vigente;
	}
}
