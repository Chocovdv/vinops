package com.vinops.bodega.mappers;

import java.util.List;

import com.vinops.bodega.dto.BodegaCreateUpdateDto;
import com.vinops.bodega.dto.BodegaDto;
import com.vinops.bodega.dto.BodegaPatchDto;
import com.vinops.bodega.entities.BodegaEntity;

public final class BodegaMapper {

    private BodegaMapper() {}

    // ============================
    // Entity -> DTO (salida)
    // ============================

    public static BodegaDto toDto(BodegaEntity e) {
        return new BodegaDto(
                e.getId(),
                e.getNombre(),
                e.getSlug(),
                e.getCif(),
                e.getTelefono(),
                e.getEmail(),
                e.getDireccion(),
                e.getLocalidad(),
                e.getProvincia(),
                e.getCp(),
                e.getPais()
        );
    }

    public static List<BodegaDto> toDtoList(List<BodegaEntity> entities) {
        return entities.stream().map(BodegaMapper::toDto).toList();
    }

    // ============================
    // DTO create/update -> Entity NUEVA (para POST)
    // ============================

    public static BodegaEntity fromCreate(BodegaCreateUpdateDto dto) {
        BodegaEntity e = new BodegaEntity();
        e.setNombre(dto.nombre());
        e.setSlug(dto.slug());
        e.setCif(dto.cif());
        e.setTelefono(dto.telefono());
        e.setEmail(dto.email());
        e.setDireccion(dto.direccion());
        e.setLocalidad(dto.localidad());
        e.setProvincia(dto.provincia());
        e.setCp(dto.cp());
        e.setPais(dto.pais());
        return e;
    }

    // ============================
    // Aplicar UPDATE completo (PUT) sobre una entity existente
    // ============================

    public static void applyUpdate(BodegaEntity target, BodegaCreateUpdateDto dto) {
        target.setNombre(dto.nombre());
        target.setSlug(dto.slug());
        target.setCif(dto.cif());
        target.setTelefono(dto.telefono());
        target.setEmail(dto.email());
        target.setDireccion(dto.direccion());
        target.setLocalidad(dto.localidad());
        target.setProvincia(dto.provincia());
        target.setCp(dto.cp());
        target.setPais(dto.pais());
    }

    // ============================
    // Aplicar PATCH parcial (solo campos no-null)
    // ============================

    public static void applyPatch(BodegaEntity target, BodegaPatchDto dto) {
        if (dto.nombre() != null)    target.setNombre(dto.nombre());
        if (dto.slug() != null)      target.setSlug(dto.slug());
        if (dto.cif() != null)       target.setCif(dto.cif());
        if (dto.telefono() != null)  target.setTelefono(dto.telefono());
        if (dto.email() != null)     target.setEmail(dto.email());
        if (dto.direccion() != null) target.setDireccion(dto.direccion());
        if (dto.localidad() != null) target.setLocalidad(dto.localidad());
        if (dto.provincia() != null) target.setProvincia(dto.provincia());
        if (dto.cp() != null)        target.setCp(dto.cp());
        if (dto.pais() != null)      target.setPais(dto.pais());
    }
}
