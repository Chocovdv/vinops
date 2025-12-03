package com.vinops.vinedo.mappers;

import java.util.List;

import com.vinops.vinedo.dto.RegistroVinedoCreateUpdateDto;
import com.vinops.vinedo.dto.RegistroVinedoDto;
import com.vinops.vinedo.dto.RegistroVinedoPatchDto;
import com.vinops.vinedo.entities.RegistroVinedoEntity;

public final class RegistroVinedoMapper {

    private RegistroVinedoMapper() {}

    // Entity -> DTO
    public static RegistroVinedoDto toDto(RegistroVinedoEntity e) {

        Long parcelaId = e.getParcela() != null ? e.getParcela().getId() : null;
        String parcelaNombre = e.getParcela() != null ? e.getParcela().getNombre() : null;

        return new RegistroVinedoDto(
                e.getId(),
                e.getTipo(),
                e.getFecha(),
                e.getDescripcion(),
                e.getProductoFitosanitario(),
                e.getPlazoSeguridadDias(),
                e.getParametro(),
                e.getValorParametro(),
                e.getKilosUva(),
                e.getGradoProbable(),
                e.getDestino(),
                parcelaId,
                parcelaNombre
        );
    }

    public static List<RegistroVinedoDto> toDtoList(List<RegistroVinedoEntity> entities) {
        return entities.stream().map(RegistroVinedoMapper::toDto).toList();
    }

    // Create DTO -> nueva Entity
    public static RegistroVinedoEntity fromCreate(RegistroVinedoCreateUpdateDto dto) {
        RegistroVinedoEntity e = new RegistroVinedoEntity();
        applyUpdate(e, dto);
        return e;
    }

    // PUT completo
    public static void applyUpdate(RegistroVinedoEntity target, RegistroVinedoCreateUpdateDto dto) {
        target.setTipo(dto.tipo());
        target.setFecha(dto.fecha());
        target.setDescripcion(dto.descripcion());
        target.setProductoFitosanitario(dto.productoFitosanitario());
        target.setPlazoSeguridadDias(dto.plazoSeguridadDias());
        target.setParametro(dto.parametro());
        target.setValorParametro(dto.valorParametro());
        target.setKilosUva(dto.kilosUva());
        target.setGradoProbable(dto.gradoProbable());
        target.setDestino(dto.destino());
    }

    // PATCH parcial
    public static void applyPatch(RegistroVinedoEntity target, RegistroVinedoPatchDto dto) {

        if (dto.tipo() != null)                target.setTipo(dto.tipo());
        if (dto.fecha() != null)               target.setFecha(dto.fecha());
        if (dto.descripcion() != null)         target.setDescripcion(dto.descripcion());
        if (dto.productoFitosanitario() != null)
            target.setProductoFitosanitario(dto.productoFitosanitario());
        if (dto.plazoSeguridadDias() != null) target.setPlazoSeguridadDias(dto.plazoSeguridadDias());
        if (dto.parametro() != null)           target.setParametro(dto.parametro());
        if (dto.valorParametro() != null)      target.setValorParametro(dto.valorParametro());
        if (dto.kilosUva() != null)            target.setKilosUva(dto.kilosUva());
        if (dto.gradoProbable() != null)       target.setGradoProbable(dto.gradoProbable());
        if (dto.destino() != null)             target.setDestino(dto.destino());
    }
}
