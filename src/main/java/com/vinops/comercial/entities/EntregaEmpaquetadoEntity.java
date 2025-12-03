package com.vinops.comercial.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vinops.inventario.entities.ConfigEmpaquetadoEntity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "entrega_empaquetado")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EntregaEmpaquetadoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Entrega a la que pertenece este registro de empaquetado
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entrega_id", nullable = false)
    private EntregaEntity entrega;

    // Configuración genérica de empaquetado (caja/estuche + botellas_por_caja)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "config_empaquetado_id", nullable = false)
    private ConfigEmpaquetadoEntity configEmpaquetado;

    @NotNull(message = "La cantidad de cajas es obligatoria")
    @Column(name = "cantidad_cajas", nullable = false)
    private Integer cantidadCajas;
}
