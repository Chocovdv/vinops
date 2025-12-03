package com.vinops.inventario.mappers;

import java.util.List;

import com.vinops.inventario.dto.ProductoCreateUpdateDto;
import com.vinops.inventario.dto.ProductoDto;
import com.vinops.inventario.dto.ProductoPatchDto;
import com.vinops.inventario.entities.ProductoEntity;

public final class ProductoMapper {

    private ProductoMapper() {}

    // ============================
    // Entity -> DTO (salida)
    // ============================

    public static ProductoDto toDto(ProductoEntity e) {
        return new ProductoDto(
                e.getId(),
                e.getNombre(),
                e.getDescripcion(),
                e.getTipoProducto(),
                e.getPrecioProfesional(),
                e.getPrecioParticular(),
                e.getFamiliaMaterial(),
                e.getStockUnidades(),
                e.getStockMinimoUnidades(),
                e.isActivo()
        );
    }

    public static List<ProductoDto> toDtoList(List<ProductoEntity> entities) {
        return entities.stream().map(ProductoMapper::toDto).toList();
    }

    // ============================
    // DTO create/update -> Entity NUEVA (para POST)
    // ============================

    public static ProductoEntity fromCreate(ProductoCreateUpdateDto dto) {
        ProductoEntity e = new ProductoEntity();
        e.setNombre(dto.nombre());
        e.setDescripcion(dto.descripcion());
        e.setTipoProducto(dto.tipoProducto());
        e.setPrecioProfesional(dto.precioProfesional());
        e.setPrecioParticular(dto.precioParticular());
        e.setFamiliaMaterial(dto.familiaMaterial());
        e.setStockUnidades(dto.stockUnidades());
        e.setStockMinimoUnidades(dto.stockMinimoUnidades());
        // baja lógica: nuevo producto activo por defecto
        e.setActivo(true);
        return e;
    }

    // ============================
    // Aplicar UPDATE completo (PUT) sobre una entity existente
    // ============================

    public static void applyUpdate(ProductoEntity target, ProductoCreateUpdateDto dto) {
        target.setNombre(dto.nombre());
        target.setDescripcion(dto.descripcion());
        // el tipoProducto se copia desde el DTO,
        // pero en el controller comprobamos que no cambie
        target.setTipoProducto(dto.tipoProducto());
        target.setPrecioProfesional(dto.precioProfesional());
        target.setPrecioParticular(dto.precioParticular());
        target.setFamiliaMaterial(dto.familiaMaterial());
        target.setStockUnidades(dto.stockUnidades());
        target.setStockMinimoUnidades(dto.stockMinimoUnidades());
        // aquí NO tocamos activo: se gestiona con /desactivar o con PATCH
    }

    // ============================
    // Aplicar PATCH parcial (solo campos no-null)
    // ============================

    public static void applyPatch(ProductoEntity target, ProductoPatchDto dto) {

        if (dto.nombre() != null)              target.setNombre(dto.nombre());
        if (dto.descripcion() != null)         target.setDescripcion(dto.descripcion());
        // OJO: ya no hay dto.tipoProducto(), no se puede cambiar el tipo por PATCH
        if (dto.precioProfesional() != null)   target.setPrecioProfesional(dto.precioProfesional());
        if (dto.precioParticular() != null)    target.setPrecioParticular(dto.precioParticular());
        if (dto.familiaMaterial() != null)     target.setFamiliaMaterial(dto.familiaMaterial());
        if (dto.stockUnidades() != null)       target.setStockUnidades(dto.stockUnidades());
        if (dto.stockMinimoUnidades() != null) target.setStockMinimoUnidades(dto.stockMinimoUnidades());
        if (dto.activo() != null)              target.setActivo(dto.activo());
    }
}
