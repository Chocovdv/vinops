package com.vinops.inventario.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vinops.bodega.entities.BodegaEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // FK multi-bodega
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bodega_id", nullable = false)
    private BodegaEntity bodega;

    // --------------------------
    // Campos comunes

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_producto", nullable = false, length = 20)
    private TipoProducto tipoProducto;

    // SOLO VINO (NULL si es MATERIAL)

    @Column(name = "precio_profesional")
    private Double precioProfesional;

    @Column(name = "precio_particular")
    private Double precioParticular;

    // SOLO MATERIAL (NULL si es VINO)

    @Enumerated(EnumType.STRING)
    @Column(name = "familia_material", length = 30)
    private FamiliaMaterial familiaMaterial;

    @Column(name = "stock_unidades", nullable = false)
    private Integer stockUnidades = 0;

    @Column(name = "stock_minimo_unidades", nullable = false)
    private Integer stockMinimoUnidades = 0;

    // Baja lógica
    @Column(name = "activo", nullable = false)
    private boolean activo = true;
}
