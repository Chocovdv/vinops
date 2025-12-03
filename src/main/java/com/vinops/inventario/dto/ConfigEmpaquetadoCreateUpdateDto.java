package com.vinops.inventario.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class ConfigEmpaquetadoCreateUpdateDto {

    @NotNull
    private Long cajaMaterialId;

    @NotNull
    @Min(1)
    private Integer botellasPorCaja;

    public Long getCajaMaterialId() {
        return cajaMaterialId;
    }

    public void setCajaMaterialId(Long cajaMaterialId) {
        this.cajaMaterialId = cajaMaterialId;
    }

    public Integer getBotellasPorCaja() {
        return botellasPorCaja;
    }

    public void setBotellasPorCaja(Integer botellasPorCaja) {
        this.botellasPorCaja = botellasPorCaja;
    }
}
