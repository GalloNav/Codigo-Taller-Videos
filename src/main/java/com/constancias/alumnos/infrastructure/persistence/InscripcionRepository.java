package com.constancias.alumnos.infrastructure.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InscripcionRepository extends JpaRepository<Inscripcion, UUID> {
    java.util.List<Inscripcion> findByAlumnoIdAndPeriodoVigenteTrue(UUID alumnoId);
}
