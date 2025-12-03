package com.vinops.comercial.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de entrada para crear / actualizar líneas de empaquetado
 * asociadas a una entrega.
 */
public record EntregaEmpaquetadoCreateUpdateDto(

        @NotNull(message = "La configuración de empaquetado es obligatoria")
        Long configEmpaquetadoId,

        @NotNull(message = "La cantidad de cajas es obligatoria")
        @Min(value = 1, message = "La cantidad de cajas debe ser al menos 1")
        Integer cantidadCajas
) {}
