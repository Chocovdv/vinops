package com.vinops.comercial.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.vinops.comercial.entities.EntregaEntity;
import com.vinops.comercial.entities.EstadoEntrega;

public interface EntregaRepository extends JpaRepository<EntregaEntity, Long> {

    @EntityGraph(attributePaths = "cliente")
    List<EntregaEntity> findByBodega_Id(Long bodegaId);

    @EntityGraph(attributePaths = "cliente")
    Optional<EntregaEntity> findByIdAndBodega_Id(Long id, Long bodegaId);

    @EntityGraph(attributePaths = "cliente")
    List<EntregaEntity> findByBodega_IdAndEstado(Long bodegaId, EstadoEntrega estado);
    
    //buscar la última entrega con un prefijo de número de albarán en una bodega
    Optional<EntregaEntity> findFirstByBodega_IdAndNumeroAlbaranStartingWithOrderByNumeroAlbaranDesc(
            Long bodegaId,
            String prefix
    );
}
