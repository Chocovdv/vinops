package com.vinops.vinedo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.vinops.vinedo.entities.TipoRegistroVinedo;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * DTO para PATCH parcial de registros de viñedo.
 */
public record RegistroVinedoPatchDto(

        TipoRegistroVinedo tipo,

        LocalDate fecha,

        @Size(max = 2000, message = "La descripción no puede superar 2000 caracteres")
        String descripcion,

        @Size(max = 150, message = "El producto fitosanitario no puede superar 150 caracteres")
        String productoFitosanitario,

        @PositiveOrZero(message = "El plazo de seguridad no puede ser negativo")
        Integer plazoSeguridadDias,

        @Size(max = 100, message = "El parámetro no puede superar 100 caracteres")
        String parametro,

        @PositiveOrZero(message = "El valor del parámetro no puede ser negativo")
        BigDecimal valorParametro,

        @PositiveOrZero(message = "Los kilos de uva no pueden ser negativos")
        BigDecimal kilosUva,

        @PositiveOrZero(message = "El grado probable no puede ser negativo")
        BigDecimal gradoProbable,

        @Size(max = 255, message = "El destino no puede superar 255 caracteres")
        String destino
) {}
