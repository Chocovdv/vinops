package com.vinops.inventario.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.vinops.inventario.dto.ProductoCreateUpdateDto;
import com.vinops.inventario.dto.ProductoDto;
import com.vinops.inventario.dto.ProductoPatchDto;
import com.vinops.inventario.entities.ProductoEntity;
import com.vinops.inventario.entities.TipoProducto;
import com.vinops.inventario.mappers.ProductoMapper;
import com.vinops.inventario.services.ProductoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
        path = "/api/{slug}/inventario/productos",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // ==========================
    // GET /api/{slug}/inventario/productos
    // (listado simple: solo activos, sin filtros)
    // ==========================
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<ProductoDto> listarTodos(@PathVariable("slug") String slug) {
        List<ProductoEntity> entities = productoService.listarPorSlugBodega(slug);
        return ProductoMapper.toDtoList(entities);
    }

    // ==========================
    // GET /api/{slug}/inventario/productos/filtrado
    // Filtros:
    //  - tipo=VINO|MATERIAL (opcional)
    //  - activos=true|false (opcional, null = ambos)
    //  - q=texto (opcional, busca en nombre/descripcion/familia)
    //  - stockCritico=true (solo materiales con stock <= mínimo)
    // ==========================
    @GetMapping("/filtrado")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<ProductoDto> listarFiltrado(
            @PathVariable("slug") String slug,
            @RequestParam(name = "tipo", required = false) TipoProducto tipo,
            @RequestParam(name = "activos", required = false) Boolean activos,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "stockCritico", required = false) Boolean stockCritico
    ) {
        List<ProductoEntity> entities =
                productoService.listarFiltrado(slug, tipo, activos, q, stockCritico);
        return ProductoMapper.toDtoList(entities);
    }

    // ==========================
    // GET /api/{slug}/inventario/productos/vinos
    // ==========================
    @GetMapping("/vinos")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<ProductoDto> listarVinos(@PathVariable("slug") String slug) {
        List<ProductoEntity> entities =
                productoService.listarPorSlugYTipo(slug, TipoProducto.VINO);
        return ProductoMapper.toDtoList(entities);
    }

    // ==========================
    // GET /api/{slug}/inventario/productos/materiales
    // ==========================
    @GetMapping("/materiales")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<ProductoDto> listarMateriales(@PathVariable("slug") String slug) {
        List<ProductoEntity> entities =
                productoService.listarPorSlugYTipo(slug, TipoProducto.MATERIAL);
        return ProductoMapper.toDtoList(entities);
    }

    // ==========================
    // GET /api/{slug}/inventario/productos/{id}
    // ==========================
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public ProductoDto obtenerPorId(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id
    ) {
        ProductoEntity entity = productoService.obtenerPorIdYSlug(slug, id);
        return ProductoMapper.toDto(entity);
    }

    // ==========================
    // POST /api/{slug}/inventario/productos
    // ==========================
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public ProductoDto crear(
            @PathVariable("slug") String slug,
            @Valid @RequestBody ProductoCreateUpdateDto body
    ) {
        ProductoEntity nueva = ProductoMapper.fromCreate(body);
        ProductoEntity guardada = productoService.crearParaBodega(slug, nueva);
        return ProductoMapper.toDto(guardada);
    }

    // ==========================
    // PUT /api/{slug}/inventario/productos/{id}
    // ==========================
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public ProductoDto actualizar(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id,
            @Valid @RequestBody ProductoCreateUpdateDto body
    ) {
        ProductoEntity existente = productoService.obtenerPorIdYSlug(slug, id);

        // No permitir cambiar de VINO a MATERIAL o viceversa
        if (!existente.getTipoProducto().equals(body.tipoProducto())) {
            throw new IllegalArgumentException(
                    "No se puede cambiar el tipo de producto (VINO/MATERIAL) de un producto ya existente"
            );
        }

        ProductoMapper.applyUpdate(existente, body);
        ProductoEntity guardado = productoService.guardarValidando(existente);
        return ProductoMapper.toDto(guardado);
    }

    // ==========================
    // PATCH /api/{slug}/inventario/productos/{id}
    // (PATCH genérico parcial)
    // ==========================
    @PatchMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public ProductoDto patch(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id,
            @Valid @RequestBody ProductoPatchDto body
    ) {
        ProductoEntity existente = productoService.obtenerPorIdYSlug(slug, id);
        ProductoMapper.applyPatch(existente, body);
        ProductoEntity guardado = productoService.guardarValidando(existente);
        return ProductoMapper.toDto(guardado);
    }

    // ==========================
    // PATCH /api/{slug}/inventario/productos/{id}/desactivar
    // (baja lógica)
    // ==========================
    @PatchMapping("/{id}/desactivar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public void desactivar(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id
    ) {
        productoService.desactivarParaBodega(slug, id);
    }
}
