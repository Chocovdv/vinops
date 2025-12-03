package com.vinops.vinedo.dto;

import java.math.BigDecimal;

/**
 * DTO de lectura para Parcela.
 */
public record ParcelaDto(
        Long id,
        String nombre,
        BigDecimal superficieHa,
        String variedadPrincipal,
        Integer altitudM,
        String notas
) {}
