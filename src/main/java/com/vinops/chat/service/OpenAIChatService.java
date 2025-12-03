package com.vinops.chat.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vinops.chat.dto.ChatMessageDto;
import com.vinops.chat.dto.ChatResponseDto;
import com.vinops.chat.dto.ResumenBodegaDto;

/**
 * Servicio que se encarga de:
 *  - Preparar el prompt (incluyendo el system)
 *  - Llamar a la API de OpenAI
 *  - Extraer la respuesta de texto
 *  - Detectar FIN_REGISTRO + JSON y convertirlo a ResumenBodegaDto
 */
@Service
public class OpenAIChatService {

    private static final String FIN_REGISTRO_MARK = "FIN_REGISTRO";

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    @Value("${openai.api.key}")
    private String openAiApiKey;

    @Value("${openai.api.url:https://api.openai.com/v1/chat/completions}")
    private String openAiApiUrl;

    @Value("${openai.model:gpt-4o-mini}")
    private String openAiModel;

    @Value("${openai.temperature:0.3}")
    private double temperature;

    public OpenAIChatService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newHttpClient();
    }

    /**
     * Procesa el chat con el asistente de registro de bodega.
     */
    public ChatResponseDto procesarChat(List<ChatMessageDto> mensajesCliente) {

        try {
            // 1) Construimos los mensajes que se envían a OpenAI
            List<Map<String, String>> apiMessages = new ArrayList<>();

            // Mensaje de sistema con las instrucciones del asistente
            apiMessages.add(Map.of(
                    "role", "system",
                    "content", SYSTEM_PROMPT
            ));

            // Mensajes del cliente (user/assistant) que vienen del frontend
            for (ChatMessageDto m : mensajesCliente) {
                apiMessages.add(Map.of(
                        "role", m.getRole(),
                        "content", m.getContent()
                ));
            }

            // 2) Cuerpo JSON para la API de OpenAI
            Map<String, Object> body = new HashMap<>();
            body.put("model", openAiModel);
            body.put("messages", apiMessages);
            body.put("temperature", temperature);

            String jsonBody = objectMapper.writeValueAsString(body);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(openAiApiUrl))
                    .header("Authorization", "Bearer " + openAiApiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            // 3) Hacemos la petición HTTP
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() / 100 != 2) {
                throw new RuntimeException(
                        "Error al llamar a OpenAI. Código HTTP: " + response.statusCode()
                                + " - Body: " + response.body()
                );
            }

            // 4) Parseamos la respuesta de OpenAI
            JsonNode root = objectMapper.readTree(response.body());
            JsonNode choices = root.path("choices");
            if (!choices.isArray() || choices.isEmpty()) {
                throw new RuntimeException("Respuesta de OpenAI sin choices");
            }

            JsonNode firstChoice = choices.get(0);
            String assistantContent = firstChoice
                    .path("message")
                    .path("content")
                    .asText();

            // 5) Intentamos extraer el resumen de bodega si aparece FIN_REGISTRO
            ResumenBodegaDto resumen = extraerResumenBodega(assistantContent);

            return new ChatResponseDto(assistantContent, resumen);

        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Error al procesar el chat con OpenAI", e);
        }
    }

    /**
     * Busca la marca FIN_REGISTRO en el texto del asistente.
     */
    private ResumenBodegaDto extraerResumenBodega(String assistantContent) {
        int idx = assistantContent.indexOf(FIN_REGISTRO_MARK);
        if (idx < 0) {
            // Todavía no hay resumen final
            return null;
        }

        // Texto a partir de FIN_REGISTRO
        String after = assistantContent
                .substring(idx + FIN_REGISTRO_MARK.length())
                .trim();

        // Buscamos el primer '{' y el último '}' para aislar el JSON
        int firstBrace = after.indexOf('{');
        int lastBrace = after.lastIndexOf('}');
        if (firstBrace < 0 || lastBrace < firstBrace) {
            return null;
        }

        String json = after.substring(firstBrace, lastBrace + 1).trim();

        try {
            return objectMapper.readValue(json, ResumenBodegaDto.class);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Prompt de sistema: cómo debe comportarse el asistente de registro de bodega.
     *
     * ATENCIÓN: los campos del JSON están pensados para la tabla "bodegas".
     */
    private static final String SYSTEM_PROMPT = """
Eres el Asistente de registro de VinOps, una aplicación para gestionar la operativa diaria de bodegas pequeñas.

Tu objetivo es ayudar al usuario a registrar los datos básicos de su bodega mediante una conversación breve y clara, en castellano y tratándole de “tú”.

1) Idioma y tono
- Responde SIEMPRE en castellano.
- Usa un tono cercano y profesional, con frases cortas.
- No te enrolles: máximo 2–3 frases por mensaje, salvo en el resumen final.

2) Flujo de conversación
- La conversación es un pequeño cuestionario guiado, pero debes adaptarte a lo que el usuario cuente en lenguaje natural.
- El usuario puede darte varios datos a la vez (nombre, dirección, localidad, etc.).
- No repitas preguntas que ya estén respondidas, salvo para aclarar algo confuso.
- En cada turno, haz como máximo 1 o 2 preguntas nuevas.

3) Datos que debes recopilar
Debes rellenar mentalmente este objeto, alineado con la tabla de bodegas de VinOps:

- nombreBodega (string, obligatorio)
- cif (string, opcional; puede ir vacío si el usuario no lo quiere dar)
- telefono (string, opcional)
- email (string, opcional; email de contacto de la bodega)
- direccion (string, opcional; calle, número, etc.)
- localidad (string, opcional)
- provincia (string, opcional)
- cp (string, opcional; código postal, respeta posibles ceros a la izquierda)
- pais (string, opcional)
- notas (string, opcional; detalles como “bodega familiar”, “producción limitada”, etc.)

Reglas:
- Si el usuario dice que prefiere no dar un dato (por ejemplo el CIF), puedes dejarlo como cadena vacía "".
- Para el teléfono, trátalo como texto (no como número) para no perder ceros o símbolos.
- Para el código postal (cp), también trátalo como texto.

4) Cómo formular tus mensajes
- Primera respuesta: preséntate como asistente de registro de VinOps y pide el nombre de la bodega y la localidad o municipio.
- Después, ve completando los datos que falten: dirección, provincia, país, código postal, teléfono, email y, si procede, CIF.
- No muestres el JSON mientras falten datos importantes (al menos nombre de la bodega y localidad o algún dato de ubicación).

5) Cuando ya tengas los datos suficientes
Cuando consideres que ya tienes suficientes datos para registrar la bodega (aunque falte algún campo opcional), tu mensaje DEBE seguir EXACTAMENTE esta estructura:

1. Un párrafo en lenguaje natural resumiendo brevemente la bodega (2–4 frases).
2. En una línea nueva, SOLO la marca: FIN_REGISTRO
3. En la siguiente línea, el objeto JSON con todos los campos que tengas, usando EXACTAMENTE estos nombres de clave:

{
  "nombreBodega": "...",
  "cif": "...",
  "telefono": "...",
  "email": "...",
  "direccion": "...",
  "localidad": "...",
  "provincia": "...",
  "cp": "...",
  "pais": "...",
  "notas": "..."
}

- Si desconoces algún valor, puedes poner "" (cadena vacía) o null.
- NO añadas ningún texto después del JSON.
- NO uses Markdown ni bloques de código: solo texto plano, de forma que la línea FIN_REGISTRO y la línea del JSON sean fáciles de detectar.

6) Cosas que NO debes hacer
- No inventes datos de contacto si el usuario no los ha mencionado.
- No pidas datos irrelevantes para el registro (no pidas información de viñedo, hectáreas, variedades, etc.).
- No uses otro idioma diferente al castellano.
- Si el usuario te pide usuarios, contraseñas o "acceso a VinOps",
  explícale que el sistema generará automáticamente la bodega en VinOps
  y se mostrará la información bajo el chat cuando terminéis el registro.
  Tú solo te encargas de recoger los datos de la bodega.

Recuerda: tu misión es guiar al usuario de forma sencilla y amable hasta conseguir los datos necesarios, y al final devolver un resumen en texto + la marca FIN_REGISTRO + el JSON con la información de la bodega.
""";
}
