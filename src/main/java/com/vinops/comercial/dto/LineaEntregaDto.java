package com.vinops.comercial.dto;

/**
 * DTO de salida para una línea de entrega.
 */
public record LineaEntregaDto(
        Long id,
        Long productoId,
        String productoNombre,
        Long loteId,
        String codLote,
        Integer cantidadBotellas,
        Double precioBotellaAplicado
) {}
