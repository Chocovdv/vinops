package com.vinops.inventario.entities;

import java.time.LocalDate;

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
@Table(name = "lotes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // FK multi-bodega -> columna bodega_id
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bodega_id", nullable = false)
    private BodegaEntity bodega;

    // FK al producto de tipo VINO -> columna producto_id
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private ProductoEntity producto;

    @Column(name = "cod_lote", nullable = false, length = 60)
    private String codLote;

    @Column(name = "campana_anio", nullable = false)
    private Short campanaAnio;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDate fechaCreacion;

    // STOCK SAGRADO DEL LOTE (en botellas)
    @Column(name = "botellas_disponibles", nullable = false)
    private Integer botellasDisponibles = 0;

    @Column(columnDefinition = "TEXT")
    private String notas;
}
