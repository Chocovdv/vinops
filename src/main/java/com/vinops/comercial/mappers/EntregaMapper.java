package com.vinops.comercial.mappers;

import java.util.List;

import com.vinops.clientes.entities.ClienteEntity;
import com.vinops.comercial.dto.EntregaCreateUpdateDto;
import com.vinops.comercial.dto.EntregaDto;
import com.vinops.comercial.dto.EntregaPatchDto;
import com.vinops.comercial.entities.EntregaEntity;

public final class EntregaMapper {

    private EntregaMapper() {}

    // Entity -> DTO
    public static EntregaDto toDto(EntregaEntity e) {
        Long clienteId = e.getCliente() != null ? e.getCliente().getId() : null;
        String clienteNombre = e.getCliente() != null ? e.getCliente().getNombre() : null;

        return new EntregaDto(
                e.getId(),
                e.getEstado(),
                e.getNumeroAlbaran(),
                e.getFecha(),
                e.isConPrecios(),
                e.getObservaciones(),
                clienteId,
                clienteNombre
        );
    }

    public static List<EntregaDto> toDtoList(List<EntregaEntity> entities) {
        return entities.stream().map(EntregaMapper::toDto).toList();
    }

    // Aplicar CREATE sobre entity nueva (sin bodega ni cliente todavía)
    public static void applyCreate(EntregaEntity target, EntregaCreateUpdateDto dto, ClienteEntity cliente) {
        target.setCliente(cliente);
        target.setFecha(dto.fecha());
        target.setConPrecios(dto.conPrecios() == null ? true : dto.conPrecios());
        target.setObservaciones(dto.observaciones());
        // estado y numeroAlbaran se gestionan en el service
    }

    // Aplicar UPDATE completo (PUT) sobre entity existente
    public static void applyUpdate(EntregaEntity target, EntregaCreateUpdateDto dto, ClienteEntity cliente) {
        target.setCliente(cliente);
        target.setFecha(dto.fecha());
        target.setConPrecios(dto.conPrecios() == null ? true : dto.conPrecios());
        target.setObservaciones(dto.observaciones());
    }

    // Aplicar PATCH parcial
    public static void applyPatch(EntregaEntity target, EntregaPatchDto dto, ClienteEntity clienteNullable) {

        if (dto.clienteId() != null && clienteNullable != null) {
            target.setCliente(clienteNullable);
        }
        if (dto.fecha() != null) {
            target.setFecha(dto.fecha());
        }
        if (dto.conPrecios() != null) {
            target.setConPrecios(dto.conPrecios());
        }
        if (dto.observaciones() != null) {
            target.setObservaciones(dto.observaciones());
        }
    }
}
