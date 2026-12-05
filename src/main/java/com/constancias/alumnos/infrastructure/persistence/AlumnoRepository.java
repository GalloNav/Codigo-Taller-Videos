package com.constancias.alumnos.infrastructure.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AlumnoRepository extends JpaRepository<Alumno, UUID> {
    java.util.List<Alumno> findTop20ByMatriculaContainingIgnoreCaseOrderByMatriculaAsc(String fragmento);
}
