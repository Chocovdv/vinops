package com.vinops.vinedo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.vinops.vinedo.entities.TipoRegistroVinedo;

/**
 * DTO de lectura para Registro de Viñedo.
 */
public record RegistroVinedoDto(
        Long id,
        TipoRegistroVinedo tipo,
        LocalDate fecha,
        String descripcion,
        String productoFitosanitario,
        Integer plazoSeguridadDias,
        String parametro,
        BigDecimal valorParametro,
        BigDecimal kilosUva,
        BigDecimal gradoProbable,
        String destino,
        Long parcelaId,
        String parcelaNombre
) {}
