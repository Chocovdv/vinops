package com.vinops.comercial.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.vinops.comercial.dto.EntregaEmpaquetadoCreateUpdateDto;
import com.vinops.comercial.dto.EntregaEmpaquetadoDto;
import com.vinops.comercial.entities.EntregaEmpaquetadoEntity;
import com.vinops.comercial.mappers.EntregaEmpaquetadoMapper;
import com.vinops.comercial.services.EntregaEmpaquetadoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
        path = "/api/{slug}/comercial/entregas/{entregaId}/empaquetado",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class EntregaEmpaquetadoController {

    private final EntregaEmpaquetadoService empaquetadoService;

    public EntregaEmpaquetadoController(EntregaEmpaquetadoService empaquetadoService) {
        this.empaquetadoService = empaquetadoService;
    }

    // ==========================
    // GET /api/{slug}/comercial/entregas/{entregaId}/empaquetado
    // ==========================
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<EntregaEmpaquetadoDto> listar(
            @PathVariable("slug") String slug,
            @PathVariable("entregaId") Long entregaId
    ) {
        List<EntregaEmpaquetadoEntity> entities =
                empaquetadoService.listarPorEntrega(slug, entregaId);
        return EntregaEmpaquetadoMapper.toDtoList(entities);
    }

    // ==========================
    // POST /api/{slug}/comercial/entregas/{entregaId}/empaquetado
    // ==========================
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public EntregaEmpaquetadoDto crear(
            @PathVariable("slug") String slug,
            @PathVariable("entregaId") Long entregaId,
            @Valid @RequestBody EntregaEmpaquetadoCreateUpdateDto body
    ) {
        EntregaEmpaquetadoEntity entity = empaquetadoService.crearLinea(
                slug,
                entregaId,
                body.configEmpaquetadoId(),
                body.cantidadCajas()
        );
        return EntregaEmpaquetadoMapper.toDto(entity);
    }

    // ==========================
    // PUT /api/{slug}/comercial/entregas/{entregaId}/empaquetado/{id}
    // ==========================
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public EntregaEmpaquetadoDto actualizar(
            @PathVariable("slug") String slug,
            @PathVariable("entregaId") Long entregaId,
            @PathVariable("id") Long id,
            @Valid @RequestBody EntregaEmpaquetadoCreateUpdateDto body
    ) {
        EntregaEmpaquetadoEntity entity = empaquetadoService.actualizarLinea(
                slug,
                entregaId,
                id,
                body.configEmpaquetadoId(),
                body.cantidadCajas()
        );
        return EntregaEmpaquetadoMapper.toDto(entity);
    }

    // ==========================
    // DELETE /api/{slug}/comercial/entregas/{entregaId}/empaquetado/{id}
    // ==========================
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public void eliminar(
            @PathVariable("slug") String slug,
            @PathVariable("entregaId") Long entregaId,
            @PathVariable("id") Long id
    ) {
        empaquetadoService.eliminarLinea(slug, entregaId, id);
    }
}
