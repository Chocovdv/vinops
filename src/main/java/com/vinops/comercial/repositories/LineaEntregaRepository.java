package com.vinops.comercial.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.vinops.comercial.entities.EstadoEntrega;
import com.vinops.comercial.entities.LineaEntregaEntity;

public interface LineaEntregaRepository extends JpaRepository<LineaEntregaEntity, Long> {

    // Todas las líneas de una entrega (con producto y lote)
    @EntityGraph(attributePaths = { "producto", "lote" })
    List<LineaEntregaEntity> findByEntrega_Id(Long entregaId);

    // Una línea concreta de una entrega (con producto y lote)
    @EntityGraph(attributePaths = { "producto", "lote" })
    Optional<LineaEntregaEntity> findByIdAndEntrega_Id(Long id, Long entregaId);

    //líneas de BORRADOR para un lote concreto en una bodega
    List<LineaEntregaEntity> findByEntrega_Bodega_IdAndEntrega_EstadoAndLote_Id(
            Long bodegaId,
            EstadoEntrega estado,
            Long loteId
    );
    
    @EntityGraph(attributePaths = { "producto", "lote" })
    Optional<LineaEntregaEntity> findByEntrega_IdAndProducto_IdAndLote_Id(
            Long entregaId,
            Long productoId,
            Long loteId
    );

}
