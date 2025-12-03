package com.vinops.vinedo.entities;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vinops.bodega.entities.BodegaEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "parcelas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParcelaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // FK multi-bodega -> bodegas.id
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bodega_id", nullable = false)
    private BodegaEntity bodega;

    @Column(nullable = false, length = 150)
    private String nombre;

    // decimal(6,2) -> BigDecimal
    @Column(name = "superficie_ha", precision = 6, scale = 2)
    private BigDecimal superficieHa;

    @Column(name = "variedad_principal", length = 100)
    private String variedadPrincipal;

    @Column(name = "altitud_m")
    private Integer altitudM;

    @Column(columnDefinition = "TEXT")
    private String notas;

}
