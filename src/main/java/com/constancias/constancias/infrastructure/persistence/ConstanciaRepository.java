package com.constancias.constancias.infrastructure.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ConstanciaRepository extends JpaRepository<Constancia, UUID> {
}
