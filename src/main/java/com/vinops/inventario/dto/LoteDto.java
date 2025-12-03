package com.vinops.inventario.dto;

import java.time.LocalDate;

/**
 * DTO de lectura para Lote.
 * Es lo que DEVUELVE la API en los GET/POST/PUT/PATCH.
 */
public record LoteDto(
        Long id,
        String codLote,
        Short campanaAnio,
        LocalDate fechaCreacion,
        Integer botellasDisponibles,
        String notas,
        Long productoId,
        String productoNombre
) {}
