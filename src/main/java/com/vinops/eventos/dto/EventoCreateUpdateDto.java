package com.vinops.eventos.dto;

import java.time.LocalDateTime;

import com.vinops.eventos.entities.TipoEvento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EventoCreateUpdateDto(

        @NotNull
        TipoEvento tipo,

        @NotBlank
        @Size(max = 150)
        String nombre,

        @NotNull
        LocalDateTime fecha,

        @Size(max = 255)
        String ubicacion,

        String descripcion
) {}
