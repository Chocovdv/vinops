package com.vinops.inventario.services;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vinops.bodega.entities.BodegaEntity;
import com.vinops.bodega.services.BodegaService;
import com.vinops.inventario.entities.FamiliaMaterial;
import com.vinops.inventario.entities.ProductoEntity;
import com.vinops.inventario.entities.TipoProducto;
import com.vinops.inventario.repositories.ProductoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final BodegaService bodegaService;

    // ========= LECTURAS =========

    /**
     * Versión "simple" clásica: solo activos, sin filtros.
     */
    public List<ProductoEntity> listarPorSlugBodega(String slugBodega) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);
        return productoRepository.findByBodega_IdAndActivoTrue(bodega.getId());
    }

    public List<ProductoEntity> listarPorSlugYTipo(String slugBodega, TipoProducto tipoProducto) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);
        return productoRepository.findByBodega_IdAndTipoProductoAndActivoTrue(
                bodega.getId(),
                tipoProducto
        );
    }

    public ProductoEntity obtenerPorIdYSlug(String slugBodega, Long productoId) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        return productoRepository.findByIdAndBodega_Id(productoId, bodega.getId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Producto no encontrado para id " + productoId +
                        " en la bodega con slug " + slugBodega
                ));
    }

    /**
     * Listado avanzado con filtros:
     * - tipoProducto: VINO / MATERIAL (null = ambos)
     * - activos:
     *      true  = solo activos
     *      false = solo inactivos
     *      null  = activos + inactivos
     * - search: texto libre en nombre, descripción, familiaMaterial
     * - stockCritico:
     *      true  = solo materiales con stock <= stockMinimo
     *      null/false = no filtra por stock
     */
    public List<ProductoEntity> listarFiltrado(
            String slugBodega,
            TipoProducto tipoProducto,
            Boolean activos,
            String search,
            Boolean stockCritico
    ) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        List<ProductoEntity> base = productoRepository.findByBodega_Id(bodega.getId());

        String searchNorm = (search != null) ? search.trim().toLowerCase() : null;

        return base.stream()
                // filtro activo / inactivo
                .filter(p -> {
                    if (activos == null) return true; // null = no filtro por activo
                    return activos ? p.isActivo() : !p.isActivo();
                })
                // filtro por tipo de producto
                .filter(p -> tipoProducto == null || p.getTipoProducto() == tipoProducto)
                // filtro texto libre
                .filter(p -> {
                    if (searchNorm == null || searchNorm.isEmpty()) return true;
                    return matchesSearch(p, searchNorm);
                })
                // filtro stock crítico (solo materiales)
                .filter(p -> {
                    if (stockCritico == null || !stockCritico) return true;
                    if (p.getTipoProducto() != TipoProducto.MATERIAL) return false;

                    Integer stock = p.getStockUnidades();
                    Integer minimo = p.getStockMinimoUnidades();
                    if (stock == null || minimo == null) return false;

                    return stock <= minimo;
                })
                .toList();
    }

    private boolean matchesSearch(ProductoEntity p, String s) {
        if (p.getNombre() != null && p.getNombre().toLowerCase().contains(s)) return true;
        if (p.getDescripcion() != null && p.getDescripcion().toLowerCase().contains(s)) return true;
        FamiliaMaterial fam = p.getFamiliaMaterial();
        if (fam != null && fam.name().toLowerCase().contains(s)) return true;
        return false;
    }

    // ========= ESCRITURAS =========

    @Transactional
    public ProductoEntity crearParaBodega(String slugBodega, ProductoEntity datos) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        datos.setId(null);
        datos.setBodega(bodega);
        // Al crear, lo dejamos activo por defecto
        datos.setActivo(true);

        return guardarValidando(datos);
    }

    /**
     * Guarda un producto (nuevo o existente) aplicando reglas:
     * - Debe tener bodega y nombre.
     * - Reglas distintas para VINO vs MATERIAL.
     * - Unicidad de nombre dentro de la bodega.
     */
    @Transactional
    public ProductoEntity guardarValidando(ProductoEntity producto) {

        if (producto.getBodega() == null || producto.getBodega().getId() == null) {
            throw new IllegalArgumentException("El producto debe tener una bodega asignada");
        }

        String nombre = producto.getNombre();
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio");
        }

        if (producto.getTipoProducto() == null) {
            throw new IllegalArgumentException("El tipo de producto es obligatorio");
        }

        // Normalizamos stocks: nunca null
        if (producto.getStockUnidades() == null) {
            producto.setStockUnidades(0);
        }
        if (producto.getStockMinimoUnidades() == null) {
            producto.setStockMinimoUnidades(0);
        }

        // Reglas según tipo
        if (producto.getTipoProducto() == TipoProducto.VINO) {
            validarComoVino(producto);
        } else if (producto.getTipoProducto() == TipoProducto.MATERIAL) {
            validarComoMaterial(producto);
        }

        // Unicidad de nombre dentro de la bodega
        Long bodegaId = producto.getBodega().getId();

        productoRepository
                .findFirstByBodega_IdAndNombreIgnoreCase(bodegaId, nombre)
                .ifPresent(other -> {
                    if (producto.getId() == null || !other.getId().equals(producto.getId())) {
                        throw new IllegalArgumentException(
                                "Ya existe otro producto con el nombre '" + nombre +
                                "' en esta bodega"
                        );
                    }
                });

        return productoRepository.save(producto);
    }

    private void validarComoVino(ProductoEntity p) {
        // Precios obligatorios (no null, >= 0; el >= 0 ya lo controla Bean Validation en el DTO)
        if (p.getPrecioProfesional() == null) {
            throw new IllegalArgumentException(
                    "En un producto de tipo VINO el precioProfesional es obligatorio"
            );
        }
        if (p.getPrecioParticular() == null) {
            throw new IllegalArgumentException(
                    "En un producto de tipo VINO el precioParticular es obligatorio"
            );
        }

        // Campos de MATERIAL no aplican
        p.setFamiliaMaterial(null);
        // Para vinos, los campos de stockUnidades los ponemos a 0 (el stock real va por lotes)
        p.setStockUnidades(0);
        p.setStockMinimoUnidades(0);
    }

    private void validarComoMaterial(ProductoEntity p) {
        if (p.getFamiliaMaterial() == null) {
            throw new IllegalArgumentException(
                    "En un producto de tipo MATERIAL la familiaMaterial es obligatoria"
            );
        }
        if (p.getStockUnidades() == null) {
            throw new IllegalArgumentException(
                    "En un producto de tipo MATERIAL el stockUnidades es obligatorio"
            );
        }
        if (p.getStockMinimoUnidades() == null) {
            throw new IllegalArgumentException(
                    "En un producto de tipo MATERIAL el stockMinimoUnidades es obligatorio"
            );
        }

        // Los precios para materiales no se usan: los ponemos a null
        p.setPrecioProfesional(null);
        p.setPrecioParticular(null);
    }

    @Transactional
    public void desactivarParaBodega(String slugBodega, Long productoId) {
        ProductoEntity existente = obtenerPorIdYSlug(slugBodega, productoId);
        existente.setActivo(false);
        productoRepository.save(existente);
    }
}
