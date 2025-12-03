// src/main/java/com/vinops/vinedo/controllers/VendimiaEstimacionController.java
package com.vinops.vinedo.controllers;

import com.vinops.vinedo.dto.VendimiaEstimacionDto;
import com.vinops.vinedo.services.RegistroVinedoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.NoSuchElementException;

import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping(
        path = "/api/{slug}/vinedo/parcelas",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
public class VendimiaEstimacionController {

    private final RegistroVinedoService registroVinedoService;

    @GetMapping("/{parcelaId}/vendimia-estimada")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public VendimiaEstimacionDto estimarVendimia(
            @PathVariable("slug") String slug,
            @PathVariable("parcelaId") Long parcelaId
    ) {
        try {
            return registroVinedoService.estimarVendimiaParaParcela(slug, parcelaId);
        } catch (NoSuchElementException e) {
            // Sin muestreos o parcela no encontrada
            throw new ResponseStatusException(NOT_FOUND, e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            // Último muestreo sin valor de parámetro, etc.
            throw new ResponseStatusException(BAD_REQUEST, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "Error calculando la estimación de vendimia",
                    e
            );
        }
    }
}
