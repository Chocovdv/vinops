package com.vinops.comercial.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

/**
 * DTO de ENTRADA para crear / actualizar una entrega en estado BORRADOR.
 * No se permite tocar estado ni numeroAlbaran desde aquí.
 */
public record EntregaCreateUpdateDto(

        @NotNull(message = "El clienteId es obligatorio")
        Long clienteId,

        @NotNull(message = "La fecha es obligatoria")
        LocalDateTime fecha,

        // si viene null, usaremos true por defecto
        Boolean conPrecios,

        String observaciones
) {}
