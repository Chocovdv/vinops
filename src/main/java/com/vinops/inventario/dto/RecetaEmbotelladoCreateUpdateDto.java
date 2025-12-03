package com.vinops.inventario.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record RecetaEmbotelladoCreateUpdateDto(

        @NotNull
        Long productoVinoId,

        @NotNull
        Long materialId,

        @NotNull
        @DecimalMin(value = "0.0") // >= 0 en anotación...
        BigDecimal cantidadPorBotella
) {}
