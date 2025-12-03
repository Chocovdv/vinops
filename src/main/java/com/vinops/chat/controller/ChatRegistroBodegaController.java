package com.vinops.chat.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.vinops.chat.dto.BodegaRegistroResultDto;
import com.vinops.chat.dto.ChatRequestDto;
import com.vinops.chat.dto.ChatResponseDto;
import com.vinops.chat.dto.ResumenBodegaDto;
import com.vinops.chat.service.OpenAIChatService;
import com.vinops.chat.service.RegistroBodegaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(path = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@Validated
public class ChatRegistroBodegaController {

    private static final Logger log = LoggerFactory.getLogger(ChatRegistroBodegaController.class);

    private final OpenAIChatService openAIChatService;
    private final RegistroBodegaService registroBodegaService;

    public ChatRegistroBodegaController(
            OpenAIChatService openAIChatService,
            RegistroBodegaService registroBodegaService
    ) {
        this.openAIChatService = openAIChatService;
        this.registroBodegaService = registroBodegaService;
    }

    /**
     * Endpoint público para el chat de registro de bodega.
     */
    @PostMapping(path = "/chat-registro-bodega", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ChatResponseDto chatRegistroBodega(@Valid @RequestBody ChatRequestDto request) {

        // 1) Pedimos respuesta al modelo de OpenAI (texto + posible ResumenBodegaDto)
        ChatResponseDto respuesta = openAIChatService.procesarChat(request.getMessages());
        ResumenBodegaDto resumen = respuesta.getResumenBodega();

        // 2) Si ya tenemos un resumen completo, intentamos crear la bodega + usuario admin
        if (resumen != null && respuesta.getNuevaBodegaId() == null) {
            try {
                BodegaRegistroResultDto result = registroBodegaService.registrarNuevaBodega(resumen);
                respuesta.setNuevaBodegaId(result.bodegaId());
                respuesta.setNuevaBodegaSlug(result.slug());
                respuesta.setAdminUsername(result.adminUsername());
                respuesta.setAdminPassword(result.adminPassword());
            } catch (Exception ex) {
                // No rompemos la conversación si hay un error de BD; solo lo registramos
                log.error("Error creando bodega/usuario admin desde el asistente IA", ex);
            }
        }

        return respuesta;
    }
}
