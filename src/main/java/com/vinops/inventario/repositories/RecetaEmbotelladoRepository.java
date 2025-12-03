package com.vinops.inventario.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.vinops.inventario.entities.RecetaEmbotelladoEntity;

public interface RecetaEmbotelladoRepository extends JpaRepository<RecetaEmbotelladoEntity, Long> {

    @EntityGraph(attributePaths = { "productoVino", "material" })
    List<RecetaEmbotelladoEntity> findByProductoVino_Bodega_SlugIgnoreCase(String slugBodega);

    @EntityGraph(attributePaths = { "productoVino", "material" })
    Optional<RecetaEmbotelladoEntity> findByIdAndProductoVino_Bodega_SlugIgnoreCase(
            Long id, String slugBodega);

    @EntityGraph(attributePaths = { "productoVino", "material" })
    List<RecetaEmbotelladoEntity> findByProductoVino_IdAndProductoVino_Bodega_SlugIgnoreCase(
            Long productoVinoId, String slugBodega);

    @EntityGraph(attributePaths = { "productoVino", "material" })
    Optional<RecetaEmbotelladoEntity> findFirstByProductoVino_IdAndMaterial_IdAndProductoVino_Bodega_SlugIgnoreCase(
            Long productoVinoId,
            Long materialId,
            String slugBodega
    );
}
