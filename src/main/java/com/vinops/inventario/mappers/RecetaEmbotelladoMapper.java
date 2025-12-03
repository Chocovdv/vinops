package com.vinops.inventario.mappers;

import java.util.List;

import com.vinops.inventario.dto.RecetaEmbotelladoDto;
import com.vinops.inventario.entities.ProductoEntity;
import com.vinops.inventario.entities.RecetaEmbotelladoEntity;

public final class RecetaEmbotelladoMapper {

    private RecetaEmbotelladoMapper() {}

    public static RecetaEmbotelladoDto toDto(RecetaEmbotelladoEntity entity) {
        if (entity == null) return null;

        ProductoEntity vino = entity.getProductoVino();
        ProductoEntity material = entity.getMaterial();

        Long vinoId = vino != null ? vino.getId() : null;
        String vinoNombre = vino != null ? vino.getNombre() : null;

        Long materialId = material != null ? material.getId() : null;
        String materialNombre = material != null ? material.getNombre() : null;

        return new RecetaEmbotelladoDto(
                entity.getId(),
                vinoId,
                vinoNombre,
                materialId,
                materialNombre,
                entity.getCantidadPorBotella()
        );
    }

    public static List<RecetaEmbotelladoDto> toDtoList(List<RecetaEmbotelladoEntity> entities) {
        return entities.stream()
                .map(RecetaEmbotelladoMapper::toDto)
                .toList();
    }
}
