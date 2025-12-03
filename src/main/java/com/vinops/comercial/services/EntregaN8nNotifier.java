package com.vinops.comercial.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vinops.bodega.entities.BodegaEntity;
import com.vinops.clientes.entities.ClienteEntity;
import com.vinops.comercial.entities.EntregaEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
public class EntregaN8nNotifier {

    private static final Logger log = LoggerFactory.getLogger(EntregaN8nNotifier.class);

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    @Value("${n8n.webhook.entrega-entregada-url:}")
    private String entregaEntregadaWebhookUrl;

    public EntregaN8nNotifier(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newHttpClient();
    }

    public void notificarEntregaEntregada(BodegaEntity bodega, EntregaEntity entrega) {
        // Si no hay URL configurada, no hacemos nada
        if (entregaEntregadaWebhookUrl == null || entregaEntregadaWebhookUrl.isBlank()) {
            log.warn("No se ha configurado la URL del webhook de n8n (n8n.webhook.entrega-entregada-url)");
            return;
        }

        try {
            ClienteEntity cliente = entrega.getCliente();

            Map<String, Object> body = new HashMap<>();

            // === Datos de la bodega ===
            body.put("slugBodega", bodega.getSlug());
            body.put("bodegaNombre", bodega.getNombre());
            body.put("bodegaEmail", bodega.getEmail()); // <- ESTE es el que lee n8n

            // === Datos de la entrega ===
            body.put("entregaId", entrega.getId());
            body.put("numeroAlbaran", entrega.getNumeroAlbaran());
            body.put("fecha", entrega.getFecha() != null
                    ? entrega.getFecha().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    : null);
            body.put("observaciones", entrega.getObservaciones());
            body.put("estado", entrega.getEstado().name());
            body.put("conPrecios", entrega.isConPrecios());

            // === Datos del cliente (por si los uso en n8n) ===
            if (cliente != null) {
                body.put("clienteId", cliente.getId());
                body.put("clienteNombre", cliente.getNombre());
                body.put("clienteEmail", cliente.getEmail());
                body.put("clienteTelefono", cliente.getTelefono());
            }

            String json = objectMapper.writeValueAsString(body);

            // LOG 1: para ver qué JSON se envía
            log.info("Enviando entrega ENTREGADA a n8n. URL: {}, body: {}", entregaEntregadaWebhookUrl, json);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(entregaEntregadaWebhookUrl))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 400) {
                log.warn("Error al notificar entrega ENTREGADA a n8n. Status: {}, body: {}",
                        response.statusCode(), response.body());
            } else {
                // LOG 2: confirmación de éxito
                log.info("Notificación de entrega ENTREGADA enviada correctamente a n8n. Status: {}",
                        response.statusCode());
            }

        } catch (Exception e) {
            // MUY IMPORTANTE: si n8n falla, NO rompemos la API
            log.error("Error llamando al webhook de n8n para entrega ENTREGADA", e);
        }
    }

}
