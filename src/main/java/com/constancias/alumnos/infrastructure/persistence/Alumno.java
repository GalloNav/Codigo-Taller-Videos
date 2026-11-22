package com.constancias.alumnos.infrastructure.persistence;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "alumnos")
public class Alumno {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@Column(name = "matricula", nullable = false, unique = true)
	private String matricula;

	@Column(name = "nombre_completo", nullable = false)
	private String nombreCompleto;

	@Column(name = "correo", nullable = false, unique = true)
	private String correo;

	@Column(name = "carrera", nullable = false)
	private String carrera;

	@Column(name = "activo", nullable = false)
	private boolean activo;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected Alumno() {
	}

	public Alumno(String matricula, String nombreCompleto, String correo, String carrera, boolean activo) {
		this.matricula = matricula;
		this.nombreCompleto = nombreCompleto;
		this.correo = correo;
		this.carrera = carrera;
		this.activo = activo;
	}

	public UUID getId() {
		return id;
	}

	public String getMatricula() {
		return matricula;
	}

	public String getNombreCompleto() {
		return nombreCompleto;
	}

	public String getCorreo() {
		return correo;
	}

	public String getCarrera() {
		return carrera;
	}

	public boolean isActivo() {
		return activo;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
