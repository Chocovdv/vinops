package com.vinops.chat.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Representa un mensaje individual del chat que viene del frontend.
 * role: "user" o "assistant"
 * content: texto del mensaje
 */
public class ChatMessageDto {

    @NotBlank
    private String role;

    @NotBlank
    private String content;

    public ChatMessageDto() {
    }

    public ChatMessageDto(String role, String content) {
        this.role = role;
        this.content = content;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
