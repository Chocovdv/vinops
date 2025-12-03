package com.vinops.inventario.mappers;

import java.util.List;

import com.vinops.inventario.dto.EventoLoteDto;
import com.vinops.inventario.entities.EventoLoteEntity;


public final class EventoLoteMapper {

    private EventoLoteMapper() {}

    public static EventoLoteDto toDto(EventoLoteEntity e) {
        Long loteId = e.getLote() != null ? e.getLote().getId() : null;
        String codLote = e.getLote() != null ? e.getLote().getCodLote() : null;

        return new EventoLoteDto(
                e.getId(),
                loteId,
                codLote,
                e.getTipoEvento(),
                e.getFecha(),
                e.getLitrosPerdidos(),
                e.getBotellasAfectadas(),
                e.getDetalle()
        );
    }

    public static List<EventoLoteDto> toDtoList(List<EventoLoteEntity> entities) {
        return entities.stream().map(EventoLoteMapper::toDto).toList();
    }
}
