package com.vinops.inventario.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.vinops.inventario.entities.LoteEntity;

public interface LoteRepository extends JpaRepository<LoteEntity, Long> {

    // Lotes de una bodega (con producto)
    @EntityGraph(attributePaths = "producto")
    List<LoteEntity> findByBodega_Id(Long bodegaId);

    // Lotes de un producto dentro de una bodega (con producto)
    @EntityGraph(attributePaths = "producto")
    List<LoteEntity> findByBodega_IdAndProducto_Id(Long bodegaId, Long productoId);

    // Un lote concreto asegurando que pertenece a la bodega (con producto)
    @EntityGraph(attributePaths = "producto")
    Optional<LoteEntity> findByIdAndBodega_Id(Long id, Long bodegaId);

    // Para comprobar unicidad de cod_lote dentro de bodega (con producto por si acaso)
    @EntityGraph(attributePaths = "producto")
    Optional<LoteEntity> findByBodega_IdAndCodLoteIgnoreCase(Long bodegaId, String codLote);
}
