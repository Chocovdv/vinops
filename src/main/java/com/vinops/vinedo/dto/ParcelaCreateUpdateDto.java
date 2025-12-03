package com.vinops.vinedo.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * DTO de ENTRADA para crear / actualizar (POST y PUT) parcelas.
 * No lleva id ni bodega: eso lo decide el backend a partir del slug.
 */
public record ParcelaCreateUpdateDto(

        @NotBlank(message = "El nombre de la parcela es obligatorio")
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
