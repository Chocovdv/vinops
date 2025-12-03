package com.vinops.chat.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

/**
 * Body que envía el frontend al endpoint /api/chat-registro-bodega.
 * Contiene TODO el histórico de mensajes (sin el system).
 */
public class ChatRequestDto {

    @NotEmpty
    @Valid
    private List<ChatMessageDto> messages;

    public ChatRequestDto() {
    }

    public ChatRequestDto(List<ChatMessageDto> messages) {
        this.messages = messages;
    }

    public List<ChatMessageDto> getMessages() {
        return messages;
    }

    public void setMessages(List<ChatMessageDto> messages) {
        this.messages = messages;
    }
}
