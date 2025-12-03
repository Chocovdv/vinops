package com.vinops.vinedo.entities;

import java.math.BigDecimal;
import java.time.LocalDate;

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
@Table(name = "registros_vinedo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroVinedoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // FK multi-bodega
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bodega_id", nullable = false)
    private BodegaEntity bodega;

    // FK parcela
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parcela_id", nullable = false)
    private ParcelaEntity parcela;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20)
    private TipoRegistroVinedo tipo;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    // --- TRATAMIENTO ---
    @Column(name = "producto_fitosanitario", length = 150)
    private String productoFitosanitario;

    @Column(name = "plazo_seguridad_dias")
    private Integer plazoSeguridadDias;

    // --- MUESTREO ---
    @Column(name = "parametro", length = 100)
    private String parametro;

    @Column(name = "valor_parametro", precision = 10, scale = 3)
    private BigDecimal valorParametro;

    // --- VENDIMIA ---
    @Column(name = "kilos_uva", precision = 10, scale = 2)
    private BigDecimal kilosUva;

    @Column(name = "grado_probable", precision = 4, scale = 2)
    private BigDecimal gradoProbable;

    // En BD se llama destino_bodega
    @Column(name = "destino_bodega", length = 255)
    private String destino;

  
}
