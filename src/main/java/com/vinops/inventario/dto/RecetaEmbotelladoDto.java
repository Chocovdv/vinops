package com.vinops.inventario.dto;

import java.math.BigDecimal;

public record RecetaEmbotelladoDto(
        Long id,
        Long productoVinoId,
        String productoVinoNombre,
        Long materialId,
        String materialNombre,
        BigDecimal cantidadPorBotella
) {}
