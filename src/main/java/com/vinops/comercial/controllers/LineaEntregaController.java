package com.vinops.comercial.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


import com.vinops.comercial.dto.DevolucionCreateDto;
import com.vinops.comercial.dto.LineaEntregaCreateUpdateDto;
import com.vinops.comercial.dto.LineaEntregaDto;
import com.vinops.comercial.entities.LineaEntregaEntity;
import com.vinops.comercial.mappers.LineaEntregaMapper;
import com.vinops.comercial.services.LineaEntregaService;
import com.vinops.inventario.entities.LoteEntity;
import com.vinops.inventario.entities.ProductoEntity;
import com.vinops.inventario.repositories.LoteRepository;
import com.vinops.inventario.repositories.ProductoRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
        path = "/api/{slug}/comercial/entregas/{entregaId}/lineas",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class LineaEntregaController {

    private final LineaEntregaService lineaService;
    private final ProductoRepository productoRepository;
    private final LoteRepository loteRepository;

    public LineaEntregaController(
            LineaEntregaService lineaService,
            ProductoRepository productoRepository,
            LoteRepository loteRepository
    ) {
        this.lineaService = lineaService;
        this.productoRepository = productoRepository;
        this.loteRepository = loteRepository;
    }

    // ==========================
    // GET /api/{slug}/comercial/entregas/{entregaId}/lineas
    // ==========================
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<LineaEntregaDto> listar(
            @PathVariable("slug") String slug,
            @PathVariable("entregaId") Long entregaId
    ) {
        List<LineaEntregaEntity> entities = lineaService.listarPorEntrega(slug, entregaId);
        return LineaEntregaMapper.toDtoList(entities);
    }

    // ==========================
    // GET /api/{slug}/comercial/entregas/{entregaId}/lineas/{id}
    // ==========================
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public LineaEntregaDto obtenerPorId(
            @PathVariable("slug") String slug,
            @PathVariable("entregaId") Long entregaId,
            @PathVariable("id") Long id
    ) {
        LineaEntregaEntity e = lineaService.obtenerPorId(slug, entregaId, id);
        return LineaEntregaMapper.toDto(e);
    }

    // ==========================
    // POST /api/{slug}/comercial/entregas/{entregaId}/lineas
    // ==========================
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public LineaEntregaDto crear(
            @PathVariable("slug") String slug,
            @PathVariable("entregaId") Long entregaId,
            @Valid @RequestBody LineaEntregaCreateUpdateDto body
    ) {
        ProductoEntity producto = productoRepository.findById(body.productoId())
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Producto no encontrado: " + body.productoId()
                ));
        LoteEntity lote = loteRepository.findById(body.loteId())
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Lote no encontrado: " + body.loteId()
                ));

        LineaEntregaEntity nueva = new LineaEntregaEntity();
        LineaEntregaMapper.applyCreateOrUpdate(nueva, body, producto, lote);

        LineaEntregaEntity guardada = lineaService.crearLinea(
                slug,
                entregaId,
                body.productoId(),
                body.loteId(),
                nueva
        );
        return LineaEntregaMapper.toDto(guardada);
    }

    // ==========================
    // PUT /api/{slug}/comercial/entregas/{entregaId}/lineas/{id}
    // ==========================
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public LineaEntregaDto actualizar(
            @PathVariable("slug") String slug,
            @PathVariable("entregaId") Long entregaId,
            @PathVariable("id") Long id,
            @Valid @RequestBody LineaEntregaCreateUpdateDto body
    ) {
        // Por simplicidad, aquí solo actualizamos cantidad y precio
        LineaEntregaEntity existente = lineaService.obtenerPorId(slug, entregaId, id);

        existente.setCantidadBotellas(body.cantidadBotellas());
        existente.setPrecioBotellaAplicado(body.precioBotellaAplicado());

        LineaEntregaEntity guardada = lineaService.actualizarLinea(slug, entregaId, id, existente);
        return LineaEntregaMapper.toDto(guardada);
    }
    
    // ==========================
    // POST /api/{slug}/comercial/entregas/{entregaId}/lineas/devolucion
    // ==========================
    @PostMapping(path = "/devolucion", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<LineaEntregaDto> registrarDevolucion(
            @PathVariable("slug") String slug,
            @PathVariable("entregaId") Long entregaId,
            @Valid @RequestBody DevolucionCreateDto body
    ) {
        // Lógica de devolución
        lineaService.registrarDevolucion(
                slug,
                entregaId,
                body.productoId(),
                body.loteId(),
                body.cantidadDevuelta()
        );

        // Devolvemos la lista actualizada de líneas
        List<LineaEntregaEntity> entities = lineaService.listarPorEntrega(slug, entregaId);
        return LineaEntregaMapper.toDtoList(entities);
    }


    // ==========================
    // DELETE /api/{slug}/comercial/entregas/{entregaId}/lineas/{id}
    // ==========================
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public void eliminar(
            @PathVariable("slug") String slug,
            @PathVariable("entregaId") Long entregaId,
            @PathVariable("id") Long id
    ) {
        lineaService.eliminarLinea(slug, entregaId, id);
    }
}
