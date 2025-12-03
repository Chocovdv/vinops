package com.vinops.inventario.mappers;

import java.util.List;

import com.vinops.inventario.dto.LoteCreateUpdateDto;
import com.vinops.inventario.dto.LoteDto;
import com.vinops.inventario.dto.LotePatchDto;
import com.vinops.inventario.entities.LoteEntity;

public final class LoteMapper {

    private LoteMapper() {}

    // ============================
    // Entity -> DTO (salida)
    // ============================

    public static LoteDto toDto(LoteEntity e) {
        Long productoId = e.getProducto() != null ? e.getProducto().getId() : null;
        String productoNombre = e.getProducto() != null ? e.getProducto().getNombre() : null;

        return new LoteDto(
                e.getId(),
                e.getCodLote(),
                e.getCampanaAnio(),
                e.getFechaCreacion(),
                e.getBotellasDisponibles(),
                e.getNotas(),
                productoId,
                productoNombre
        );
    }

    public static List<LoteDto> toDtoList(List<LoteEntity> entities) {
        return entities.stream().map(LoteMapper::toDto).toList();
    }

    // ============================
    // DTO create/update -> aplicar sobre entity NUEVA (create)
    // ============================

    public static void applyCreate(LoteEntity target, LoteCreateUpdateDto dto) {
        // Ojo: aquí NO tocamos bodega ni producto ni botellas
        target.setCodLote(dto.codLote());
        target.setCampanaAnio(dto.campanaAnio());
        target.setFechaCreacion(dto.fechaCreacion());
        target.setNotas(dto.notas());
    }

    // ============================
    // Aplicar UPDATE completo (PUT) sobre una entity existente
    // ============================

    public static void applyUpdate(LoteEntity target, LoteCreateUpdateDto dto) {
        // No cambiamos bodega ni producto
        target.setCodLote(dto.codLote());
        target.setCampanaAnio(dto.campanaAnio());
        target.setFechaCreacion(dto.fechaCreacion());
        target.setNotas(dto.notas());
    }

    // ============================
    // Aplicar PATCH parcial (solo campos no-null)
    // ============================

    public static void applyPatch(LoteEntity target, LotePatchDto dto) {

        if (dto.codLote() != null) {
            target.setCodLote(dto.codLote());
        }
        if (dto.campanaAnio() != null) {
            target.setCampanaAnio(dto.campanaAnio());
        }
        if (dto.fechaCreacion() != null) {
            target.setFechaCreacion(dto.fechaCreacion());
        }
        if (dto.notas() != null) {
            target.setNotas(dto.notas());
        }
    }
}
