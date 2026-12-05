package com.constancias.constancias.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Último número de folio asignado en cada año.
 */
@Entity
@Table(name = "folios")
public class Folio {

	@Id
	@Column(name = "anio", nullable = false, updatable = false)
	private Short anio;

	@Column(name = "ultimo_numero", nullable = false)
	private int ultimoNumero;

	protected Folio() {
	}

	public Folio(short anio, int ultimoNumero) {
		this.anio = anio;
		this.ultimoNumero = ultimoNumero;
	}

	public Short getAnio() {
		return anio;
	}

	public int getUltimoNumero() {
		return ultimoNumero;
	}

	public int incrementarNumero() {
		return ++ultimoNumero;
	}
}
