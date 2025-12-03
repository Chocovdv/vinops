package com.vinops.inventario.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "config_empaquetado")
public class ConfigEmpaquetadoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Caja / estuche (producto MATERIAL)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "caja_material_id", nullable = false)
    private ProductoEntity cajaMaterial;

    @Column(name = "botellas_por_caja", nullable = false)
    private Integer botellasPorCaja;

    // ===== getters & setters =====

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ProductoEntity getCajaMaterial() {
        return cajaMaterial;
    }

    public void setCajaMaterial(ProductoEntity cajaMaterial) {
        this.cajaMaterial = cajaMaterial;
    }

    public Integer getBotellasPorCaja() {
        return botellasPorCaja;
    }

    public void setBotellasPorCaja(Integer botellasPorCaja) {
        this.botellasPorCaja = botellasPorCaja;
    }
}
