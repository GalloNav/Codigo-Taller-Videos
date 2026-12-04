package com.constancias.constancias.infrastructure.persistence;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FolioRepository extends JpaRepository<Folio, Short> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select folio from Folio folio where folio.anio = :anio")
	Optional<Folio> findByAnioForUpdate(@Param("anio") short anio);
}
