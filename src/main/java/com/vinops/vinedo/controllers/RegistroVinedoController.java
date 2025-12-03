package com.vinops.vinedo.controllers;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.vinops.vinedo.dto.RegistroVinedoCreateUpdateDto;
import com.vinops.vinedo.dto.RegistroVinedoDto;
import com.vinops.vinedo.dto.RegistroVinedoPatchDto;
import com.vinops.vinedo.entities.RegistroVinedoEntity;
import com.vinops.vinedo.entities.TipoRegistroVinedo;
import com.vinops.vinedo.mappers.RegistroVinedoMapper;
import com.vinops.vinedo.services.RegistroVinedoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(
        path = "/api/{slug}/vinedo/parcelas/{parcelaId}/registros",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
public class RegistroVinedoController {

    private final RegistroVinedoService registroService;

    // ==========================
    // GET lista con filtros
    // ==========================
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<RegistroVinedoDto> listar(
            @PathVariable("slug") String slug,
            @PathVariable("parcelaId") Long parcelaId,
            @RequestParam(name = "tipo", required = false) TipoRegistroVinedo tipo,
            @RequestParam(name = "desde", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(name = "hasta", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta
    ) {
        List<RegistroVinedoEntity> entities =
                registroService.listarFiltrado(slug, parcelaId, tipo, desde, hasta);
        return RegistroVinedoMapper.toDtoList(entities);
    }

    // ==========================
    // GET uno por id
    // ==========================
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public RegistroVinedoDto obtenerPorId(
            @PathVariable("slug") String slug,
            @PathVariable("parcelaId") Long parcelaId,
            @PathVariable("id") Long id
    ) {
        RegistroVinedoEntity entity =
                registroService.obtenerPorIdYSlugYParcela(slug, parcelaId, id);
        return RegistroVinedoMapper.toDto(entity);
    }

    // ==========================
    // POST crear
    // ==========================
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public RegistroVinedoDto crear(
            @PathVariable("slug") String slug,
            @PathVariable("parcelaId") Long parcelaId,
            @Valid @RequestBody RegistroVinedoCreateUpdateDto body
    ) {
        RegistroVinedoEntity nuevo = RegistroVinedoMapper.fromCreate(body);
        RegistroVinedoEntity guardado =
                registroService.crearParaParcela(slug, parcelaId, nuevo);
        return RegistroVinedoMapper.toDto(guardado);
    }

    // ==========================
    // PUT actualizar COMPLETO
    // ==========================
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public RegistroVinedoDto actualizar(
            @PathVariable("slug") String slug,
            @PathVariable("parcelaId") Long parcelaId,
            @PathVariable("id") Long id,
            @Valid @RequestBody RegistroVinedoCreateUpdateDto body
    ) {
        RegistroVinedoEntity existente =
                registroService.obtenerPorIdYSlugYParcela(slug, parcelaId, id);

        RegistroVinedoMapper.applyUpdate(existente, body);
        RegistroVinedoEntity guardado = registroService.guardarValidando(existente);

        return RegistroVinedoMapper.toDto(guardado);
    }

    // ==========================
    // PATCH parcial
    // ==========================
    @PatchMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public RegistroVinedoDto patch(
            @PathVariable("slug") String slug,
            @PathVariable("parcelaId") Long parcelaId,
            @PathVariable("id") Long id,
            @Valid @RequestBody RegistroVinedoPatchDto body
    ) {
        RegistroVinedoEntity existente =
                registroService.obtenerPorIdYSlugYParcela(slug, parcelaId, id);

        RegistroVinedoMapper.applyPatch(existente, body);
        RegistroVinedoEntity guardado = registroService.guardarValidando(existente);

        return RegistroVinedoMapper.toDto(guardado);
    }

    // ==========================
    // DELETE
    // ==========================
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public void eliminar(
            @PathVariable("slug") String slug,
            @PathVariable("parcelaId") Long parcelaId,
            @PathVariable("id") Long id
    ) {
        registroService.eliminarParaParcela(slug, parcelaId, id);
    }
}
