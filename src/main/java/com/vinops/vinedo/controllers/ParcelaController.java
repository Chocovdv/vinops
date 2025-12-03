package com.vinops.vinedo.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.vinops.vinedo.dto.ParcelaCreateUpdateDto;
import com.vinops.vinedo.dto.ParcelaDto;
import com.vinops.vinedo.dto.ParcelaPatchDto;
import com.vinops.vinedo.entities.ParcelaEntity;
import com.vinops.vinedo.mappers.ParcelaMapper;
import com.vinops.vinedo.services.ParcelaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
        path = "/api/{slug}/vinedo/parcelas",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class ParcelaController {

    private final ParcelaService parcelaService;

    public ParcelaController(ParcelaService parcelaService) {
        this.parcelaService = parcelaService;
    }

    // ==========================
    // GET /api/{slug}/vinedo/parcelas
    // ==========================
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<ParcelaDto> listar(@PathVariable("slug") String slug) {
        List<ParcelaEntity> entities = parcelaService.listarPorSlugBodega(slug);
        return ParcelaMapper.toDtoList(entities);
    }

    // ==========================
    // GET /api/{slug}/vinedo/parcelas/{id}
    // ==========================
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public ParcelaDto obtenerPorId(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id
    ) {
        ParcelaEntity entity = parcelaService.obtenerPorIdYSlug(slug, id);
        return ParcelaMapper.toDto(entity);
    }

    // ==========================
    // POST /api/{slug}/vinedo/parcelas
    // ==========================
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public ParcelaDto crear(
            @PathVariable("slug") String slug,
            @Valid @RequestBody ParcelaCreateUpdateDto body
    ) {
        ParcelaEntity nueva = ParcelaMapper.fromCreate(body);
        ParcelaEntity guardada = parcelaService.crearParaBodega(slug, nueva);
        return ParcelaMapper.toDto(guardada);
    }

    // ==========================
    // PUT /api/{slug}/vinedo/parcelas/{id}
    // ==========================
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public ParcelaDto actualizar(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id,
            @Valid @RequestBody ParcelaCreateUpdateDto body
    ) {
        ParcelaEntity existente = parcelaService.obtenerPorIdYSlug(slug, id);
        ParcelaMapper.applyUpdate(existente, body);
        ParcelaEntity guardada = parcelaService.guardarValidando(existente);
        return ParcelaMapper.toDto(guardada);
    }

    // ==========================
    // PATCH /api/{slug}/vinedo/parcelas/{id}
    // ==========================
    @PatchMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public ParcelaDto patch(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id,
            @Valid @RequestBody ParcelaPatchDto body
    ) {
        ParcelaEntity existente = parcelaService.obtenerPorIdYSlug(slug, id);
        ParcelaMapper.applyPatch(existente, body);
        ParcelaEntity guardada = parcelaService.guardarValidando(existente);
        return ParcelaMapper.toDto(guardada);
    }

    // ==========================
    // DELETE /api/{slug}/vinedo/parcelas/{id}
    // ==========================
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public void eliminar(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id
    ) {
        parcelaService.eliminarParaBodega(slug, id);
    }
}
