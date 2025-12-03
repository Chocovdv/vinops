package com.vinops.eventos.mappers;

import java.util.List;

import com.vinops.eventos.dto.EventoCreateUpdateDto;
import com.vinops.eventos.dto.EventoDto;
import com.vinops.eventos.dto.EventoPatchDto;
import com.vinops.eventos.entities.EventoEntity;

public final class EventoMapper {

    private EventoMapper() {
    }

    public static EventoDto toDto(EventoEntity entity) {
        if (entity == null) {
            return null;
        }

        return new EventoDto(
                entity.getId(),
                entity.getTipo(),
                entity.getNombre(),
                entity.getFecha(),
                entity.getUbicacion(),
                entity.getDescripcion()
        );
    }

    public static List<EventoDto> toDtoList(List<EventoEntity> entities) {
        return entities.stream()
                .map(EventoMapper::toDto)
                .toList();
    }

    public static EventoEntity fromCreate(EventoCreateUpdateDto dto) {
        EventoEntity entity = new EventoEntity();
        applyUpdate(entity, dto);
        return entity;
    }

    public static void applyUpdate(EventoEntity entity, EventoCreateUpdateDto dto) {
        entity.setTipo(dto.tipo());
        entity.setNombre(dto.nombre());
        entity.setFecha(dto.fecha());
        entity.setUbicacion(dto.ubicacion());
        entity.setDescripcion(dto.descripcion());
        // bodega, createdAt, updatedAt los gestiona el servicio / BD
    }

    public static void applyPatch(EventoEntity entity, EventoPatchDto dto) {
        if (dto.tipo() != null) {
            entity.setTipo(dto.tipo());
        }
        if (dto.nombre() != null) {
            entity.setNombre(dto.nombre());
        }
        if (dto.fecha() != null) {
            entity.setFecha(dto.fecha());
        }
        if (dto.ubicacion() != null) {
            entity.setUbicacion(dto.ubicacion());
        }
        if (dto.descripcion() != null) {
            entity.setDescripcion(dto.descripcion());
        }
    }
}
