package com.vinops.comercial.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * DTO de ENTRADA para crear / actualizar líneas de entrega.
 */
public record LineaEntregaCreateUpdateDto(

        @NotNull(message = "El productoId es obligatorio")
        Long productoId,

        @NotNull(message = "El loteId es obligatorio")
        Long loteId,

        // Permitimos positivo o negativo (ventas / devoluciones),
        // solo exigimos que no sea null. La regla "≠ 0" ya la tienes en el service.
        @NotNull(message = "La cantidad de botellas es obligatoria")
        Integer cantidadBotellas,

        @NotNull(message = "El precio por botella es obligatorio")
        @PositiveOrZero(message = "El precio por botella no puede ser negativo")
        Double precioBotellaAplicado
) {}
