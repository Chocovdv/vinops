package com.vinops.inventario.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.vinops.inventario.dto.LoteCreateUpdateDto;
import com.vinops.inventario.dto.LoteDto;
import com.vinops.inventario.dto.LotePatchDto;
import com.vinops.inventario.entities.LoteEntity;
import com.vinops.inventario.mappers.LoteMapper;
import com.vinops.inventario.services.LoteService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
        path = "/api/{slug}/inventario/lotes",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class LoteController {

    private final LoteService loteService;

    public LoteController(LoteService loteService) {
        this.loteService = loteService;
    }

    // ==========================
    // GET /api/{slug}/inventario/lotes
    // ==========================
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<LoteDto> listarTodos(@PathVariable("slug") String slug) {
        List<LoteEntity> entities = loteService.listarPorSlugBodega(slug);
        return LoteMapper.toDtoList(entities);
    }

    // ==========================
    // GET /api/{slug}/inventario/lotes/filtrado
    //
    // Parámetros opcionales:
    //  - productoId: solo lotes de ese vino
    //  - campanaAnio: filtra por campaña
    //  - soloConStock=true: solo lotes con botellasDisponibles > 0
    //  - q: texto libre en codLote, notas o nombre del vino
    // ==========================
    @GetMapping("/filtrado")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<LoteDto> listarFiltrado(
            @PathVariable("slug") String slug,
            @RequestParam(name = "productoId", required = false) Long productoId,
            @RequestParam(name = "campanaAnio", required = false) Short campanaAnio,
            @RequestParam(name = "soloConStock", required = false) Boolean soloConStock,
            @RequestParam(name = "q", required = false) String q
    ) {
        List<LoteEntity> entities = loteService.listarFiltrado(
                slug,
                productoId,
                campanaAnio,
                soloConStock,
                q
        );
        return LoteMapper.toDtoList(entities);
    }

    // ==========================
    // GET /api/{slug}/inventario/lotes/{id}
    // ==========================
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public LoteDto obtenerPorId(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id
    ) {
        LoteEntity entity = loteService.obtenerPorIdYSlug(slug, id);
        return LoteMapper.toDto(entity);
    }

    // ==========================
    // GET /api/{slug}/inventario/lotes/producto/{productoId}
    // (lotes de un vino concreto)
    // ==========================
    @GetMapping("/producto/{productoId}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<LoteDto> listarPorProducto(
            @PathVariable("slug") String slug,
            @PathVariable("productoId") Long productoId
    ) {
        List<LoteEntity> entities = loteService.listarPorSlugYProducto(slug, productoId);
        return LoteMapper.toDtoList(entities);
    }

    // ==========================
    // POST /api/{slug}/inventario/lotes
    // ==========================
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public LoteDto crear(
            @PathVariable("slug") String slug,
            @Valid @RequestBody LoteCreateUpdateDto body
    ) {
        LoteEntity nuevo = new LoteEntity();
        // rellenamos campos básicos (codLote, campana, fecha, notas)
        LoteMapper.applyCreate(nuevo, body);
        // bodega, producto y stock se asignan en el service
        LoteEntity guardado = loteService.crearParaBodegaYProducto(slug, body.productoId(), nuevo);
        return LoteMapper.toDto(guardado);
    }

    // ==========================
    // PUT /api/{slug}/inventario/lotes/{id}
    // ==========================
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public LoteDto actualizar(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id,
            @Valid @RequestBody LoteCreateUpdateDto body
    ) {
        // Recuperamos lote asegurando que pertenece a esa bodega
        LoteEntity existente = loteService.obtenerPorIdYSlug(slug, id);

        // Regla de negocio: no se puede cambiar el producto de un lote
        if (!existente.getProducto().getId().equals(body.productoId())) {
            throw new IllegalArgumentException(
                    "No se puede cambiar el producto de un lote existente"
            );
        }

        LoteMapper.applyUpdate(existente, body);
        LoteEntity guardado = loteService.guardarValidando(existente);
        return LoteMapper.toDto(guardado);
    }

    // ==========================
    // PATCH /api/{slug}/inventario/lotes/{id}
    // (PATCH genérico parcial: sin tocar producto ni stock)
    // ==========================
    @PatchMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public LoteDto patch(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id,
            @Valid @RequestBody LotePatchDto body
    ) {
        LoteEntity existente = loteService.obtenerPorIdYSlug(slug, id);
        LoteMapper.applyPatch(existente, body);
        LoteEntity guardado = loteService.guardarValidando(existente);
        return LoteMapper.toDto(guardado);
    }
    
 // ==========================
    // DELETE /api/{slug}/inventario/lotes/{id}
    // ==========================
//    @DeleteMapping("/{id}")
//    @ResponseStatus(HttpStatus.NO_CONTENT)
//    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
//    public void eliminar(
//            @PathVariable("slug") String slug,
//            @PathVariable("id") Long id
//    ) {
//        loteService.eliminarLote(slug, id);
//    }
}
