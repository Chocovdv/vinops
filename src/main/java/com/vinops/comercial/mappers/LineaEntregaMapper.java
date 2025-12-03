package com.vinops.comercial.mappers;

import java.util.List;

import com.vinops.comercial.dto.LineaEntregaCreateUpdateDto;
import com.vinops.comercial.dto.LineaEntregaDto;
import com.vinops.comercial.entities.LineaEntregaEntity;
import com.vinops.inventario.entities.LoteEntity;
import com.vinops.inventario.entities.ProductoEntity;

public final class LineaEntregaMapper {

    private LineaEntregaMapper() {}

    // Entity -> DTO
    public static LineaEntregaDto toDto(LineaEntregaEntity e) {
        Long productoId = e.getProducto() != null ? e.getProducto().getId() : null;
        String productoNombre = e.getProducto() != null ? e.getProducto().getNombre() : null;
        Long loteId = e.getLote() != null ? e.getLote().getId() : null;
        String codLote = e.getLote() != null ? e.getLote().getCodLote() : null;

        return new LineaEntregaDto(
                e.getId(),
                productoId,
                productoNombre,
                loteId,
                codLote,
                e.getCantidadBotellas(),
                e.getPrecioBotellaAplicado()
        );
    }

    public static List<LineaEntregaDto> toDtoList(List<LineaEntregaEntity> entities) {
        return entities.stream().map(LineaEntregaMapper::toDto).toList();
    }

    // Aplicar datos de create/update sobre entity
    public static void applyCreateOrUpdate(
            LineaEntregaEntity target,
            LineaEntregaCreateUpdateDto dto,
            ProductoEntity producto,
            LoteEntity lote
    ) {
        target.setProducto(producto);
        target.setLote(lote);
        target.setCantidadBotellas(dto.cantidadBotellas());
        target.setPrecioBotellaAplicado(dto.precioBotellaAplicado());
    }
}
