package com.vinops.vinedo.services;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

@Service
public class VendimiaMlService {

    // Coeficientes aprendidos con scikit-learn

    private static final double INTERCEPT         = 271.255290;
    private static final double COEF_BRIX         = -0.815961;   // valorParametro (ej. Brix)
    private static final double COEF_GRADO        = 2.982654;   // gradoProbable
    private static final double COEF_DIA_DEL_ANYO = -1.076251;  // day-of-year

    public double estimarDiasHastaVendimia(
            double valorParametro,
            Double gradoProbable,
            LocalDate fechaMuestreo
    ) {
        double grado = (gradoProbable != null) ? gradoProbable : 0.0;
        int dayOfYear = fechaMuestreo.getDayOfYear();

        double pred = INTERCEPT
                + COEF_BRIX * valorParametro
                + COEF_GRADO * grado
                + COEF_DIA_DEL_ANYO * dayOfYear;

        if (pred < 0) pred = 0;
        return pred;
    }

    public LocalDate estimarFechaVendimia(
            double valorParametro,
            Double gradoProbable,
            LocalDate fechaMuestreo
    ) {
        int dias = (int) Math.round(
                estimarDiasHastaVendimia(valorParametro, gradoProbable, fechaMuestreo)
        );
        return fechaMuestreo.plusDays(dias);
    }
}
