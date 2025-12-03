package com.vinops.eventos.dto;

import java.time.LocalDateTime;

import com.vinops.eventos.entities.TipoEvento;

import jakarta.validation.constraints.Size;

public record EventoPatchDto(

        TipoEvento tipo,

        @Size(max = 150)
        String nombre,

        LocalDateTime fecha,

        @Size(max = 255)
        String ubicacion,

        String descripcion
) {}
