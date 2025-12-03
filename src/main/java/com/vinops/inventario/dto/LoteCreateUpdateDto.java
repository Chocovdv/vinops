package com.vinops.inventario.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO de ENTRADA para crear / actualizar (POST y PUT) lotes.
 *
 * Ojo: el stock (botellasDisponibles) NO se toca desde aquí:
 * se gestiona solo por embotellado y entregas.
 */
public record LoteCreateUpdateDto(

        @NotNull(message = "El productoId es obligatorio")
        Long productoId,

        @NotBlank(message = "El código de lote es obligatorio")
        @Size(max = 60, message = "El código de lote no puede superar los 60 caracteres")
        String codLote,

        @NotNull(message = "El año de campaña es obligatorio")
        Short campanaAnio,

        @NotNull(message = "La fecha de creación del lote es obligatoria")
        LocalDate fechaCreacion,

        String notas
) {}
