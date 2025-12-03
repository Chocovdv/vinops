package com.vinops.inventario.dto;

import java.math.BigDecimal;

public record RecetaEmbotelladoPatchDto(

        Long materialId,
        BigDecimal cantidadPorBotella
) {}
