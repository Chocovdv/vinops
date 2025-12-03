package com.vinops.vinedo.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vinops.vinedo.entities.ParcelaEntity;

public interface ParcelaRepository extends JpaRepository<ParcelaEntity, Long> {

    // Todas las parcelas de una bodega
    List<ParcelaEntity> findByBodega_Id(Long bodegaId);

    // Una parcela concreta de una bodega
    Optional<ParcelaEntity> findByIdAndBodega_Id(Long id, Long bodegaId);

    // Para comprobar unicidad de nombre dentro de una bodega
    Optional<ParcelaEntity> findByBodega_IdAndNombreIgnoreCase(Long bodegaId, String nombre);
}
