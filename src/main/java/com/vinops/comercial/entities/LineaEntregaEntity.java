package com.vinops.comercial.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vinops.inventario.entities.LoteEntity;
import com.vinops.inventario.entities.ProductoEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "lineas_entrega")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LineaEntregaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // FK entrega
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entrega_id", nullable = false)
    private EntregaEntity entrega;

    // FK producto (vino)
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private ProductoEntity producto;

    // FK lote (de ese vino)
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lote_id", nullable = false)
    private LoteEntity lote;

    @NotNull(message = "La cantidad de botellas es obligatoria")
    @Column(name = "cantidad_botellas", nullable = false)
    private Integer cantidadBotellas;

    @NotNull(message = "El precio aplicado es obligatorio")
    @Column(name = "precio_botella_aplicado", nullable = false)
    private Double precioBotellaAplicado;
}
