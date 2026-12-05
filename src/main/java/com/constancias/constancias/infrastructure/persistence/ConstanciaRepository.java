package com.constancias.constancias.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ConstanciaRepository extends JpaRepository<Constancia, UUID> {

	List<Constancia> findByAlumnoIdOrderByEmitidaEnDesc(UUID alumnoId);

	/**
	 * Busca la constancia que tiene el folio indicado.
	 *
	 * @param folio folio único de la constancia
	 * @return la constancia encontrada, o vacío si no existe
	 */
	Optional<Constancia> findByFolio(String folio);
}
