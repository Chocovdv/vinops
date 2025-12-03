package com.vinops.comercial.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Size;

/**
 * DTO para PATCH parcial de una entrega.
 * Solo se permite tocar campos de cabecera (no estado ni numeroAlbaran).
 */
public record EntregaPatchDto(

        Long clienteId,

        LocalDateTime fecha,

        Boolean conPrecios,

        @Size(max = 1000, message = "Las observaciones no pueden superar los 1000 caracteres")
        String observaciones
) {}

