package com.vinops.eventos.dto;

import java.time.LocalDateTime;

import com.vinops.eventos.entities.TipoEvento;

public record EventoDto(
        Long id,
        TipoEvento tipo,
        String nombre,
        LocalDateTime fecha,
        String ubicacion,
        String descripcion
) {}
