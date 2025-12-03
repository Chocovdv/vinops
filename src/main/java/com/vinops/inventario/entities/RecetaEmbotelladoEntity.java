package com.vinops.inventario.entities;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vinops.inventario.entities.ProductoEntity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "receta_embotellado")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecetaEmbotelladoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Vino (no se serializa directo para evitar bucles/lazy)
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_vino_id", nullable = false)
    private ProductoEntity productoVino;

    // Material (cápsula, etiqueta, etc.)
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "material_id", nullable = false)
    private ProductoEntity material;

    @Column(name = "cantidad_por_botella", nullable = false, precision = 10, scale = 3)
    private BigDecimal cantidadPorBotella;
}
