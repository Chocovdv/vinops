package com.vinops.inventario.services;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vinops.bodega.entities.BodegaEntity;
import com.vinops.bodega.services.BodegaService;
import com.vinops.inventario.entities.LoteEntity;
import com.vinops.inventario.entities.ProductoEntity;
import com.vinops.inventario.entities.TipoProducto;
import com.vinops.inventario.repositories.LoteRepository;
import com.vinops.inventario.repositories.ProductoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LoteService {

    private final LoteRepository loteRepository;
    private final ProductoRepository productoRepository;
    private final BodegaService bodegaService;

    // ========= LECTURAS =========

    public List<LoteEntity> listarPorSlugBodega(String slugBodega) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);
        return loteRepository.findByBodega_Id(bodega.getId());
    }

    public List<LoteEntity> listarPorSlugYProducto(String slugBodega, Long productoId) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        // Aseguramos que el producto existe y es VINO
        ProductoEntity producto = productoRepository.findByIdAndBodega_Id(productoId, bodega.getId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Producto no encontrado para id " + productoId +
                        " en la bodega con slug " + slugBodega
                ));

        if (producto.getTipoProducto() != TipoProducto.VINO) {
            throw new IllegalArgumentException("Solo se pueden listar lotes de productos de tipo VINO");
        }

        return loteRepository.findByBodega_IdAndProducto_Id(bodega.getId(), productoId);
    }

    public LoteEntity obtenerPorIdYSlug(String slugBodega, Long loteId) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        return loteRepository.findByIdAndBodega_Id(loteId, bodega.getId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Lote no encontrado para id " + loteId +
                        " en la bodega con slug " + slugBodega
                ));
    }

    /**
     * Listado avanzado con filtros:
     * - productoId: solo lotes de ese producto (null = todos)
     * - campanaAnio: filtra por campaña (null = todas)
     * - soloConStock:
     *      true  = solo lotes con botellasDisponibles > 0
     *      null/false = no filtra por stock
     * - search (q): texto libre en codLote, notas o nombre del vino
     */
    public List<LoteEntity> listarFiltrado(
            String slugBodega,
            Long productoId,
            Short campanaAnio,
            Boolean soloConStock,
            String search
    ) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        // Base: todos los lotes de la bodega, opcionalmente filtrados por producto
        List<LoteEntity> base;

        if (productoId != null) {
            // Validamos producto y que sea VINO
            ProductoEntity producto = productoRepository.findByIdAndBodega_Id(productoId, bodega.getId())
                    .orElseThrow(() -> new NoSuchElementException(
                            "Producto no encontrado para id " + productoId +
                            " en la bodega con slug " + slugBodega
                    ));

            if (producto.getTipoProducto() != TipoProducto.VINO) {
                throw new IllegalArgumentException("Solo se pueden filtrar lotes de productos de tipo VINO");
            }

            base = loteRepository.findByBodega_IdAndProducto_Id(bodega.getId(), productoId);
        } else {
            base = loteRepository.findByBodega_Id(bodega.getId());
        }

        String searchNorm = (search != null) ? search.trim().toLowerCase() : null;

        return base.stream()
                // filtro por campaña
                .filter(l -> campanaAnio == null ||
                        (l.getCampanaAnio() != null && l.getCampanaAnio().equals(campanaAnio)))
                // filtro stock > 0 si soloConStock = true
                .filter(l -> {
                    if (soloConStock == null || !soloConStock) return true;
                    Integer stock = l.getBotellasDisponibles();
                    return stock != null && stock > 0;
                })
                // filtro texto libre
                .filter(l -> {
                    if (searchNorm == null || searchNorm.isEmpty()) return true;
                    return matchesSearch(l, searchNorm);
                })
                .toList();
    }

    private boolean matchesSearch(LoteEntity l, String s) {
        if (l.getCodLote() != null &&
                l.getCodLote().toLowerCase().contains(s)) return true;

        if (l.getNotas() != null &&
                l.getNotas().toLowerCase().contains(s)) return true;

        if (l.getProducto() != null &&
                l.getProducto().getNombre() != null &&
                l.getProducto().getNombre().toLowerCase().contains(s)) return true;

        return false;
    }

    // ========= ESCRITURAS =========

    @Transactional
    public LoteEntity crearParaBodegaYProducto(String slugBodega, Long productoId, LoteEntity datos) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        ProductoEntity producto = productoRepository.findByIdAndBodega_Id(productoId, bodega.getId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Producto no encontrado para id " + productoId +
                        " en la bodega con slug " + slugBodega
                ));

        if (producto.getTipoProducto() != TipoProducto.VINO) {
            throw new IllegalArgumentException("Solo se pueden crear lotes para productos de tipo VINO");
        }

        // Unicidad de cod_lote dentro de la bodega
        loteRepository.findByBodega_IdAndCodLoteIgnoreCase(bodega.getId(), datos.getCodLote())
                .ifPresent(existing -> {
                    throw new IllegalArgumentException(
                            "Ya existe un lote con código " + datos.getCodLote() +
                            " en la bodega " + slugBodega
                    );
                });

        datos.setId(null);
        datos.setBodega(bodega);
        datos.setProducto(producto);

        // STOCK SAGRADO: un lote nace con 0 botellas.
        datos.setBotellasDisponibles(0);

        return loteRepository.save(datos);
    }

    /**
     * Guarda un lote existente aplicando reglas:
     * - No cambiar producto ni bodega.
     * - Mantener unicidad de cod_lote dentro de la bodega.
     */
    @Transactional
    public LoteEntity guardarValidando(LoteEntity lote) {

        if (lote.getBodega() == null || lote.getBodega().getId() == null) {
            throw new IllegalArgumentException("El lote debe tener una bodega asignada");
        }
        if (lote.getProducto() == null || lote.getProducto().getId() == null) {
            throw new IllegalArgumentException("El lote debe tener un producto asignado");
        }
        if (lote.getProducto().getTipoProducto() != TipoProducto.VINO) {
            throw new IllegalArgumentException("El lote debe pertenecer a un producto de tipo VINO");
        }

        // Comprobar unicidad de cod_lote (permitiendo el mismo registro)
        loteRepository.findByBodega_IdAndCodLoteIgnoreCase(
                        lote.getBodega().getId(),
                        lote.getCodLote()
                )
                .ifPresent(other -> {
                    if (!other.getId().equals(lote.getId())) {
                        throw new IllegalArgumentException(
                                "Ya existe otro lote con código " + lote.getCodLote() +
                                " en esta bodega"
                        );
                    }
                });

        // MUY IMPORTANTE: aquí NO tocamos botellasDisponibles.
        // Solo se modificará desde el módulo de embotellados / entregas.

        return loteRepository.save(lote);
    }
}
