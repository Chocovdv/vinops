package com.vinops.vinedo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VendimiaEstimacionDto(
        Long parcelaId,
        Long muestreoId,
        String parametro,
        BigDecimal valorParametro,
        BigDecimal gradoProbableMuestreo,
        LocalDate fechaMuestreo,
        double diasRestantes,
        LocalDate fechaVendimiaEstimada
) {}
