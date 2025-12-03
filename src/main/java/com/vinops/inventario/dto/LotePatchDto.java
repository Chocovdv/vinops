package com.vinops.inventario.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Size;

/**
 * DTO para actualizaciones parciales (PATCH) de Lote.
 * Todos los campos son opcionales: si vienen null, no se tocan.
 *
 * No incluimos productoId ni botellasDisponibles:
 * - producto de un lote no se cambia
 * - stock solo se toca desde embotellados/entregas.
 */
public record LotePatchDto(

        @Size(max = 60, message = "El código de lote no puede superar los 60 caracteres")
        String codLote,

        Short campanaAnio,

        LocalDate fechaCreacion,

        String notas
) {}
