package com.constancias.constancias.infrastructure.persistence;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ConstanciaRepository extends JpaRepository<Constancia, UUID> {

	List<Constancia> findByAlumnoIdOrderByEmitidaEnDesc(UUID alumnoId);
}
