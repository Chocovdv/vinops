package com.vinops.eventos.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.vinops.eventos.entities.EventoEntity;
import com.vinops.eventos.entities.TipoEvento;

public interface EventoRepository extends JpaRepository<EventoEntity, Long> {

    List<EventoEntity> findByBodega_Id(Long bodegaId);

    Optional<EventoEntity> findByIdAndBodega_Id(Long id, Long bodegaId);

    @Query("""
            SELECT e
            FROM EventoEntity e
            WHERE e.bodega.id = :bodegaId
              AND (:tipo IS NULL OR e.tipo = :tipo)
              AND (:desde IS NULL OR e.fecha >= :desde)
              AND (:hasta IS NULL OR e.fecha <= :hasta)
              AND (
                   :q IS NULL OR
                   LOWER(e.nombre) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(e.ubicacion) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(e.descripcion) LIKE LOWER(CONCAT('%', :q, '%'))
              )
            ORDER BY e.fecha DESC
            """)
    List<EventoEntity> buscarFiltrado(
            @Param("bodegaId") Long bodegaId,
            @Param("tipo") TipoEvento tipo,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            @Param("q") String q
    );
}
