package com.vinops.comercial.services;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vinops.bodega.entities.BodegaEntity;
import com.vinops.comercial.entities.EntregaEmpaquetadoEntity;
import com.vinops.comercial.entities.EntregaEntity;
import com.vinops.comercial.entities.EstadoEntrega;
import com.vinops.comercial.repositories.EntregaEmpaquetadoRepository;
import com.vinops.inventario.entities.ConfigEmpaquetadoEntity;
import com.vinops.inventario.entities.ProductoEntity;
import com.vinops.inventario.entities.TipoProducto;
import com.vinops.inventario.repositories.ConfigEmpaquetadoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EntregaEmpaquetadoService {

    private final EntregaService entregaService;
    private final EntregaEmpaquetadoRepository empaquetadoRepository;
    private final ConfigEmpaquetadoRepository configEmpaquetadoRepository;

    // ===== Lecturas =====

    public List<EntregaEmpaquetadoEntity> listarPorEntrega(String slugBodega, Long entregaId) {
        EntregaEntity entrega = entregaService.obtenerPorIdYSlug(slugBodega, entregaId);
        return empaquetadoRepository.findByEntrega_Id(entrega.getId());
    }

    public EntregaEmpaquetadoEntity obtenerPorId(String slugBodega, Long entregaId, Long id) {
        EntregaEntity entrega = entregaService.obtenerPorIdYSlug(slugBodega, entregaId);

        return empaquetadoRepository.findByIdAndEntrega_Id(id, entrega.getId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Línea de empaquetado no encontrada para id " + id +
                        " en la entrega " + entregaId
                ));
    }

    // ===== Escrituras =====

    @Transactional
    public EntregaEmpaquetadoEntity crearLinea(
            String slugBodega,
            Long entregaId,
            Long configEmpaquetadoId,
            Integer cantidadCajas
    ) {
        EntregaEntity entrega = entregaService.obtenerPorIdYSlug(slugBodega, entregaId);

        if (entrega.getEstado() != EstadoEntrega.BORRADOR) {
            throw new IllegalArgumentException(
                    "Solo se puede modificar el empaquetado de entregas en estado BORRADOR"
            );
        }

        ConfigEmpaquetadoEntity config = obtenerConfigValidaParaEntrega(entrega, configEmpaquetadoId);

        if (cantidadCajas == null || cantidadCajas <= 0) {
            throw new IllegalArgumentException("La cantidad de cajas debe ser mayor que 0");
        }

        // Si ya existe una línea con esta configuración, sumamos cantidades
        Optional<EntregaEmpaquetadoEntity> existenteOpt =
                empaquetadoRepository.findByEntrega_IdAndConfigEmpaquetado_Id(entrega.getId(), config.getId());

        if (existenteOpt.isPresent()) {
            EntregaEmpaquetadoEntity existente = existenteOpt.get();
            int actual = existente.getCantidadCajas() != null ? existente.getCantidadCajas() : 0;
            existente.setCantidadCajas(actual + cantidadCajas);
            return existente;
        }

        EntregaEmpaquetadoEntity nueva = EntregaEmpaquetadoEntity.builder()
                .entrega(entrega)
                .configEmpaquetado(config)
                .cantidadCajas(cantidadCajas)
                .build();

        return empaquetadoRepository.save(nueva);
    }

    @Transactional
    public EntregaEmpaquetadoEntity actualizarLinea(
            String slugBodega,
            Long entregaId,
            Long id,
            Long configEmpaquetadoId,
            Integer cantidadCajas
    ) {
        EntregaEntity entrega = entregaService.obtenerPorIdYSlug(slugBodega, entregaId);

        if (entrega.getEstado() != EstadoEntrega.BORRADOR) {
            throw new IllegalArgumentException(
                    "Solo se puede modificar el empaquetado de entregas en estado BORRADOR"
            );
        }

        EntregaEmpaquetadoEntity existente = obtenerPorId(slugBodega, entregaId, id);

        if (cantidadCajas == null || cantidadCajas <= 0) {
            throw new IllegalArgumentException("La cantidad de cajas debe ser mayor que 0");
        }

        ConfigEmpaquetadoEntity config = obtenerConfigValidaParaEntrega(entrega, configEmpaquetadoId);

        // ¿Hay otra línea en la entrega con esta misma configuración?
        Optional<EntregaEmpaquetadoEntity> otraOpt =
                empaquetadoRepository.findByEntrega_IdAndConfigEmpaquetado_Id(entrega.getId(), config.getId());

        if (otraOpt.isPresent() && !otraOpt.get().getId().equals(existente.getId())) {
            // Fusionamos cantidades en la otra línea y eliminamos esta
            EntregaEmpaquetadoEntity otra = otraOpt.get();
            int base = otra.getCantidadCajas() != null ? otra.getCantidadCajas() : 0;
            otra.setCantidadCajas(base + cantidadCajas);
            empaquetadoRepository.delete(existente);
            return otra;
        }

        existente.setConfigEmpaquetado(config);
        existente.setCantidadCajas(cantidadCajas);
        return existente;
    }

    @Transactional
    public void eliminarLinea(String slugBodega, Long entregaId, Long id) {
        EntregaEntity entrega = entregaService.obtenerPorIdYSlug(slugBodega, entregaId);

        if (entrega.getEstado() != EstadoEntrega.BORRADOR) {
            throw new IllegalArgumentException(
                    "Solo se puede modificar el empaquetado de entregas en estado BORRADOR"
            );
        }

        EntregaEmpaquetadoEntity existente = obtenerPorId(slugBodega, entregaId, id);
        empaquetadoRepository.delete(existente);
    }

    // ===== Validación de la configuración de empaquetado =====

    private ConfigEmpaquetadoEntity obtenerConfigValidaParaEntrega(
            EntregaEntity entrega,
            Long configEmpaquetadoId
    ) {
        if (configEmpaquetadoId == null) {
            throw new IllegalArgumentException("La configuración de empaquetado es obligatoria");
        }

        ConfigEmpaquetadoEntity config = configEmpaquetadoRepository.findById(configEmpaquetadoId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Configuración de empaquetado no encontrada: " + configEmpaquetadoId
                ));

        ProductoEntity caja = config.getCajaMaterial();
        if (caja == null || caja.getBodega() == null) {
            throw new IllegalArgumentException("La configuración de empaquetado no tiene caja asociada correctamente");
        }

        BodegaEntity bodegaCaja = caja.getBodega();
        if (!bodegaCaja.getId().equals(entrega.getBodega().getId())) {
            throw new IllegalArgumentException(
                    "La caja/estuche del empaquetado no pertenece a la misma bodega que la entrega"
            );
        }

        if (caja.getTipoProducto() != TipoProducto.MATERIAL) {
            throw new IllegalArgumentException(
                    "La configuración de empaquetado debe utilizar un producto de tipo MATERIAL"
            );
        }

        return config;
    }
}
