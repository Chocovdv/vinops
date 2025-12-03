package com.vinops.inventario.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EmbotelladoCreateDto(

        @NotNull(message = "La fecha del embotellado es obligatoria")
        LocalDateTime fecha,

        @NotNull(message = "Las botellas producidas son obligatorias")
        @Positive(message = "Las botellas producidas deben ser mayores que cero")
        Integer botellasProducidas,

        String detalle // opcional, texto libre
) {}
