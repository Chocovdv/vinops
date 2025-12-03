package com.vinops.inventario.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.vinops.inventario.entities.TipoEventoLote;

public record EventoLoteDto(
        Long id,
        Long loteId,
        String codLote,
        TipoEventoLote tipoEvento,
        LocalDateTime fecha,
        BigDecimal litrosPerdidos,
        Integer botellasAfectadas,
        String detalle
) {}
