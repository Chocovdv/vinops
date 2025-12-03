package com.vinops.comercial.dto;

/**
 * DTO de lectura para el empaquetado usado en una entrega.
 */
public record EntregaEmpaquetadoDto(
        Long id,
        Long configEmpaquetadoId,
        Long cajaMaterialId,
        String cajaMaterialNombre,
        Integer botellasPorCaja,
        Integer cantidadCajas
) {}
