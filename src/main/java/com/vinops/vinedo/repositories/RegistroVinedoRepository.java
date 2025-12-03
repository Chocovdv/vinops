package com.vinops.vinedo.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.vinops.vinedo.entities.RegistroVinedoEntity;
import com.vinops.vinedo.entities.TipoRegistroVinedo;

public interface RegistroVinedoRepository extends JpaRepository<RegistroVinedoEntity, Long> {

    // Registros de una parcela concreta dentro de una bodega
    @EntityGraph(attributePaths = "parcela")
    List<RegistroVinedoEntity> findByBodega_IdAndParcela_Id(Long bodegaId, Long parcelaId);

    // Un registro concreto asegurando bodega + parcela
    @EntityGraph(attributePaths = "parcela")
    Optional<RegistroVinedoEntity> findByIdAndBodega_IdAndParcela_Id(
            Long id,
            Long bodegaId,
            Long parcelaId
    );

    // Último muestreo (por fecha desc) de una parcela en una bodega
    @EntityGraph(attributePaths = "parcela")
    Optional<RegistroVinedoEntity>
    findTopByBodega_IdAndParcela_IdAndTipoOrderByFechaDesc(
            Long bodegaId,
            Long parcelaId,
            TipoRegistroVinedo tipo
    );
}
