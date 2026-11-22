package com.constancias.notificaciones.infrastructure.persistence;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * {@code constanciaId} y {@code alumnoId} son referencias lógicas a otros módulos, sin FK.
 */
@Entity
@Table(name = "notificacion_envios",
		uniqueConstraints = @UniqueConstraint(name = "uk_notificacion_envios_constancia_tipo", columnNames = { "constancia_id", "tipo" }))
public class NotificacionEnvio {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@Column(name = "constancia_id", nullable = false)
	private UUID constanciaId;

	@Column(name = "alumno_id", nullable = false)
	private UUID alumnoId;

	@Column(name = "tipo", nullable = false)
	private String tipo;

	@Column(name = "estado", nullable = false)
	private String estado;

	@Column(name = "enviado_en")
	private Instant enviadoEn;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected NotificacionEnvio() {
	}

	public NotificacionEnvio(UUID constanciaId, UUID alumnoId, String tipo, String estado, Instant enviadoEn) {
		this.constanciaId = constanciaId;
		this.alumnoId = alumnoId;
		this.tipo = tipo;
		this.estado = estado;
		this.enviadoEn = enviadoEn;
	}

	public UUID getId() {
		return id;
	}

	public UUID getConstanciaId() {
		return constanciaId;
	}

	public UUID getAlumnoId() {
		return alumnoId;
	}

	public String getTipo() {
		return tipo;
	}

	public String getEstado() {
		return estado;
	}

	public Instant getEnviadoEn() {
		return enviadoEn;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
