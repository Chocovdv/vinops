package com.vinops.inventario.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vinops.inventario.entities.ProductoEntity;
import com.vinops.inventario.entities.RecetaEmbotelladoEntity;
import com.vinops.inventario.entities.TipoProducto;
import com.vinops.inventario.repositories.ProductoRepository;
import com.vinops.inventario.repositories.RecetaEmbotelladoRepository;

@Service
@Transactional(readOnly = true)
public class RecetaEmbotelladoService {

    private final RecetaEmbotelladoRepository recetaRepo;
    private final ProductoRepository productoRepository;

    public RecetaEmbotelladoService(
            RecetaEmbotelladoRepository recetaRepo,
            ProductoRepository productoRepository
    ) {
        this.recetaRepo = recetaRepo;
        this.productoRepository = productoRepository;
    }

    // ======== helpers ========

    private ProductoEntity obtenerProductoEnBodegaPorIdYSlug(Long productoId, String slugBodega) {
        return productoRepository.findByIdAndBodega_SlugIgnoreCase(productoId, slugBodega)
                .orElseThrow(() -> new NoSuchElementException(
                        "Producto no encontrado en esta bodega: " + productoId
                ));
    }

    private void validarTipos(ProductoEntity vino, ProductoEntity material) {
        if (vino.getTipoProducto() != TipoProducto.VINO) {
            throw new IllegalArgumentException("productoVinoId debe ser un producto de tipo VINO");
        }
        if (material.getTipoProducto() != TipoProducto.MATERIAL) {
            throw new IllegalArgumentException("materialId debe ser un producto de tipo MATERIAL");
        }
    }

    private void validarCantidad(BigDecimal cantidad) {
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("cantidadPorBotella debe ser > 0");
        }
    }

    private void validarNoDuplicado(String slug, Long vinoId, Long materialId, Long ignoreId) {
        recetaRepo
            .findFirstByProductoVino_IdAndMaterial_IdAndProductoVino_Bodega_SlugIgnoreCase(
                    vinoId, materialId, slug
            )
            .ifPresent(existing -> {
                if (ignoreId == null || !existing.getId().equals(ignoreId)) {
                    throw new IllegalArgumentException(
                            "Ya existe una fila de receta para ese vino y ese material"
                    );
                }
            });
    }

    // ======== listados ========

    public List<RecetaEmbotelladoEntity> listarPorSlugBodega(String slug) {
        return recetaRepo.findByProductoVino_Bodega_SlugIgnoreCase(slug);
    }

    public RecetaEmbotelladoEntity obtenerPorIdYSlug(String slug, Long id) {
        return recetaRepo.findByIdAndProductoVino_Bodega_SlugIgnoreCase(id, slug)
                .orElseThrow(() -> new NoSuchElementException(
                        "Receta de embotellado no encontrada para esta bodega: " + id
                ));
    }

    public List<RecetaEmbotelladoEntity> listarPorProductoVinoYSlug(String slug, Long productoVinoId) {
        return recetaRepo.findByProductoVino_IdAndProductoVino_Bodega_SlugIgnoreCase(productoVinoId, slug);
    }

    // ======== crear / actualizar / eliminar ========

    @Transactional
    public RecetaEmbotelladoEntity crearParaBodega(
            String slug,
            Long productoVinoId,
            Long materialId,
            BigDecimal cantidadPorBotella
    ) {
        ProductoEntity vino = obtenerProductoEnBodegaPorIdYSlug(productoVinoId, slug);
        ProductoEntity material = obtenerProductoEnBodegaPorIdYSlug(materialId, slug);

        validarTipos(vino, material);
        validarCantidad(cantidadPorBotella);
        validarNoDuplicado(slug, productoVinoId, materialId, null);

        RecetaEmbotelladoEntity entity = new RecetaEmbotelladoEntity();
        entity.setProductoVino(vino);
        entity.setMaterial(material);
        entity.setCantidadPorBotella(cantidadPorBotella);

        return recetaRepo.save(entity);
    }

    @Transactional
    public RecetaEmbotelladoEntity guardarValidando(String slug, RecetaEmbotelladoEntity entity) {
        validarTipos(entity.getProductoVino(), entity.getMaterial());
        validarCantidad(entity.getCantidadPorBotella());
        validarNoDuplicado(
                slug,
                entity.getProductoVino().getId(),
                entity.getMaterial().getId(),
                entity.getId()
        );
        return recetaRepo.save(entity);
    }

    @Transactional
    public void eliminarParaBodega(String slug, Long id) {
        RecetaEmbotelladoEntity existente = obtenerPorIdYSlug(slug, id);
        recetaRepo.delete(existente);
    }
}
