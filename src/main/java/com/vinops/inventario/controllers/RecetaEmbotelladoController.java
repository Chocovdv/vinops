package com.vinops.inventario.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.vinops.inventario.dto.RecetaEmbotelladoCreateUpdateDto;
import com.vinops.inventario.dto.RecetaEmbotelladoDto;
import com.vinops.inventario.dto.RecetaEmbotelladoPatchDto;
import com.vinops.inventario.entities.ProductoEntity;
import com.vinops.inventario.entities.RecetaEmbotelladoEntity;
import com.vinops.inventario.mappers.RecetaEmbotelladoMapper;
import com.vinops.inventario.repositories.ProductoRepository;
import com.vinops.inventario.services.RecetaEmbotelladoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
        path = "/api/{slug}/inventario/receta-embotellado",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class RecetaEmbotelladoController {

    private final RecetaEmbotelladoService recetaService;
    private final ProductoRepository productoRepository;

    public RecetaEmbotelladoController(
            RecetaEmbotelladoService recetaService,
            ProductoRepository productoRepository
    ) {
        this.recetaService = recetaService;
        this.productoRepository = productoRepository;
    }

    // ==========================
    // GET /api/{slug}/inventario/receta-embotellado
    // ==========================
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<RecetaEmbotelladoDto> listar(@PathVariable("slug") String slug) {
        List<RecetaEmbotelladoEntity> entities = recetaService.listarPorSlugBodega(slug);
        return RecetaEmbotelladoMapper.toDtoList(entities);
    }

    // ==========================
    // GET /api/{slug}/inventario/receta-embotellado/{id}
    // ==========================
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public RecetaEmbotelladoDto obtenerPorId(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id
    ) {
        RecetaEmbotelladoEntity entity = recetaService.obtenerPorIdYSlug(slug, id);
        return RecetaEmbotelladoMapper.toDto(entity);
    }

    // ==========================
    // GET /api/{slug}/inventario/receta-embotellado/producto/{productoId}
    // ==========================
    @GetMapping("/producto/{productoId}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<RecetaEmbotelladoDto> listarPorProducto(
            @PathVariable("slug") String slug,
            @PathVariable("productoId") Long productoId
    ) {
        List<RecetaEmbotelladoEntity> entities =
                recetaService.listarPorProductoVinoYSlug(slug, productoId);
        return RecetaEmbotelladoMapper.toDtoList(entities);
    }

    // ==========================
    // POST /api/{slug}/inventario/receta-embotellado
    // ==========================
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public RecetaEmbotelladoDto crear(
            @PathVariable("slug") String slug,
            @Valid @RequestBody RecetaEmbotelladoCreateUpdateDto body
    ) {
        RecetaEmbotelladoEntity entity = recetaService.crearParaBodega(
                slug,
                body.productoVinoId(),
                body.materialId(),
                body.cantidadPorBotella()
        );
        return RecetaEmbotelladoMapper.toDto(entity);
    }

    // ==========================
    // PUT /api/{slug}/inventario/receta-embotellado/{id}
    // ==========================
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public RecetaEmbotelladoDto actualizar(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id,
            @Valid @RequestBody RecetaEmbotelladoCreateUpdateDto body
    ) {
        RecetaEmbotelladoEntity existente = recetaService.obtenerPorIdYSlug(slug, id);

        ProductoEntity vino = productoRepository
                .findByIdAndBodega_SlugIgnoreCase(body.productoVinoId(), slug)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Producto vino no encontrado en esta bodega: " + body.productoVinoId()
                ));

        ProductoEntity material = productoRepository
                .findByIdAndBodega_SlugIgnoreCase(body.materialId(), slug)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Producto material no encontrado en esta bodega: " + body.materialId()
                ));

        existente.setProductoVino(vino);
        existente.setMaterial(material);
        existente.setCantidadPorBotella(body.cantidadPorBotella());

        RecetaEmbotelladoEntity guardado = recetaService.guardarValidando(slug, existente);
        return RecetaEmbotelladoMapper.toDto(guardado);
    }

    // ==========================
    // PATCH /api/{slug}/inventario/receta-embotellado/{id}
    // ==========================
    @PatchMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public RecetaEmbotelladoDto patch(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id,
            @Valid @RequestBody RecetaEmbotelladoPatchDto body
    ) {
        RecetaEmbotelladoEntity existente = recetaService.obtenerPorIdYSlug(slug, id);

        if (body.materialId() != null) {
            ProductoEntity material = productoRepository
                    .findByIdAndBodega_SlugIgnoreCase(body.materialId(), slug)
                    .orElseThrow(() -> new java.util.NoSuchElementException(
                            "Producto material no encontrado en esta bodega: " + body.materialId()
                    ));
            existente.setMaterial(material);
        }

        if (body.cantidadPorBotella() != null) {
            existente.setCantidadPorBotella(body.cantidadPorBotella());
        }

        RecetaEmbotelladoEntity guardado = recetaService.guardarValidando(slug, existente);
        return RecetaEmbotelladoMapper.toDto(guardado);
    }

    // ==========================
    // DELETE /api/{slug}/inventario/receta-embotellado/{id}
    // ==========================
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public void eliminar(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id
    ) {
        recetaService.eliminarParaBodega(slug, id);
    }
}
