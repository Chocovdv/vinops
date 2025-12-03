package com.vinops.inventario.dto;

import jakarta.validation.constraints.Min;

public class ConfigEmpaquetadoPatchDto {

    // Opcionales: si vienen en el JSON, se aplican

    private Long cajaMaterialId;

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
