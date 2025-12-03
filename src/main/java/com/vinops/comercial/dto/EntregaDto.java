package com.vinops.comercial.dto;

import java.time.LocalDateTime;

import com.vinops.comercial.entities.EstadoEntrega;

/**
 * DTO de salida (lectura) para entrega.
 */
public record EntregaDto(
        Long id,
        EstadoEntrega estado,
        String numeroAlbaran,
        LocalDateTime fecha,
        boolean conPrecios,
        String observaciones,
        Long clienteId,
        String clienteNombre
) {}
