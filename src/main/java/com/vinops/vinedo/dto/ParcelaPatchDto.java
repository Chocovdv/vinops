package com.vinops.vinedo.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * DTO para actualizaciones parciales (PATCH) de parcela.
 * Todos los campos son opcionales: si vienen null, no se tocan.
 */
public record ParcelaPatchDto(

        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String nombre,

        @PositiveOrZero(message = "La superficie no puede ser negativa")
        BigDecimal superficieHa,

        @Size(max = 100, message = "La variedad principal no puede superar los 100 caracteres")
        String variedadPrincipal,

        @PositiveOrZero(message = "La altitud no puede ser negativa")
        Integer altitudM,

        String notas
) {}
