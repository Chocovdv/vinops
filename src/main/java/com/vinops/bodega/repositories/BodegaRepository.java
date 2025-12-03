package com.vinops.bodega.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vinops.bodega.entities.BodegaEntity;

public interface BodegaRepository extends JpaRepository<BodegaEntity, Long> {

    // Buscar bodega por su slug
	Optional<BodegaEntity> findBySlugIgnoreCase(String slug);
}
