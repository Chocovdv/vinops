package com.vinops.vinedo.mappers;

import java.util.List;

import com.vinops.vinedo.dto.ParcelaCreateUpdateDto;
import com.vinops.vinedo.dto.ParcelaDto;
import com.vinops.vinedo.dto.ParcelaPatchDto;
import com.vinops.vinedo.entities.ParcelaEntity;

public final class ParcelaMapper {

    private ParcelaMapper() {}

    // ============================
    // Entity -> DTO (salida)
    // ============================

    public static ParcelaDto toDto(ParcelaEntity e) {
        return new ParcelaDto(
                e.getId(),
                e.getNombre(),
                e.getSuperficieHa(),
                e.getVariedadPrincipal(),
                e.getAltitudM(),
                e.getNotas()
        );
    }

    public static List<ParcelaDto> toDtoList(List<ParcelaEntity> entities) {
        return entities.stream().map(ParcelaMapper::toDto).toList();
    }

    // ============================
    // DTO create/update -> Entity NUEVA (para POST)
    // ============================

    public static ParcelaEntity fromCreate(ParcelaCreateUpdateDto dto) {
        ParcelaEntity e = new ParcelaEntity();
        e.setNombre(dto.nombre());
        e.setSuperficieHa(dto.superficieHa());
        e.setVariedadPrincipal(dto.variedadPrincipal());
        e.setAltitudM(dto.altitudM());
        e.setNotas(dto.notas());
        return e;
    }

    // ============================
    // Aplicar UPDATE completo (PUT) sobre una entity existente
    // ============================

    public static void applyUpdate(ParcelaEntity target, ParcelaCreateUpdateDto dto) {
        target.setNombre(dto.nombre());
        target.setSuperficieHa(dto.superficieHa());
        target.setVariedadPrincipal(dto.variedadPrincipal());
        target.setAltitudM(dto.altitudM());
        target.setNotas(dto.notas());
    }

    // ============================
    // Aplicar PATCH parcial (solo campos no-null)
    // ============================

    public static void applyPatch(ParcelaEntity target, ParcelaPatchDto dto) {
        if (dto.nombre() != null)             target.setNombre(dto.nombre());
        if (dto.superficieHa() != null)       target.setSuperficieHa(dto.superficieHa());
        if (dto.variedadPrincipal() != null)  target.setVariedadPrincipal(dto.variedadPrincipal());
        if (dto.altitudM() != null)           target.setAltitudM(dto.altitudM());
        if (dto.notas() != null)              target.setNotas(dto.notas());
    }
}
