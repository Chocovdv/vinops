package com.vinops.inventario.dto;

public class ConfigEmpaquetadoDto {

    private Long id;
    private Long cajaMaterialId;
    private String cajaMaterialNombre;
    private Integer botellasPorCaja;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCajaMaterialId() {
        return cajaMaterialId;
    }

    public void setCajaMaterialId(Long cajaMaterialId) {
        this.cajaMaterialId = cajaMaterialId;
    }

    public String getCajaMaterialNombre() {
        return cajaMaterialNombre;
    }

    public void setCajaMaterialNombre(String cajaMaterialNombre) {
        this.cajaMaterialNombre = cajaMaterialNombre;
    }

    public Integer getBotellasPorCaja() {
        return botellasPorCaja;
    }

    public void setBotellasPorCaja(Integer botellasPorCaja) {
        this.botellasPorCaja = botellasPorCaja;
    }
}
