package com.vinops.inventario.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vinops.inventario.entities.ProductoEntity;
import com.vinops.inventario.entities.TipoProducto;

public interface ProductoRepository extends JpaRepository<ProductoEntity, Long> {

    //  Todos los productos (activos + inactivos) de una bodega
    List<ProductoEntity> findByBodega_Id(Long bodegaId);

    // Lista todos los productos activos de una bodega
    List<ProductoEntity> findByBodega_IdAndActivoTrue(Long bodegaId);

    // Lista productos activos de una bodega filtrando por tipo (VINO/MATERIAL)
    List<ProductoEntity> findByBodega_IdAndTipoProductoAndActivoTrue(
            Long bodegaId,
            TipoProducto tipoProducto
    );

    // Busca un producto por id dentro de una bodega
    Optional<ProductoEntity> findByIdAndBodega_Id(Long id, Long bodegaId);

    //  Usado en guardarValidando para comprobar unicidad del nombre
    Optional<ProductoEntity> findFirstByBodega_IdAndNombreIgnoreCase(Long bodegaId, String nombre);

    // (Opcional) por si lo quieres reutilizar desde otros sitios
    boolean existsByBodega_IdAndNombreIgnoreCase(Long bodegaId, String nombre);

    Optional<ProductoEntity> findByIdAndBodega_SlugIgnoreCase(Long id, String slugBodega);

}
