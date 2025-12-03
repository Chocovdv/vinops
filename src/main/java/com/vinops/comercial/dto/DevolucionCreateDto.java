package com.vinops.comercial.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record DevolucionCreateDto(

        @NotNull(message = "El productoId es obligatorio")
        Long productoId,

        @NotNull(message = "El loteId es obligatorio")
        Long loteId,

        @NotNull(message = "La cantidad devuelta es obligatoria")
        @Min(value = 1, message = "La cantidad devuelta debe ser mayor que 0")
        Integer cantidadDevuelta
) {}
