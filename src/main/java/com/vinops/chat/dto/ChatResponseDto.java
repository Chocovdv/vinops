package com.vinops.chat.dto;

/**
 * Respuesta que devolverá el endpoint /api/chat-registro-bodega
 * al frontend de Astro/React.
 *
 * reply: texto completo de la respuesta del asistente (incluido FIN_REGISTRO si aparece).
 * resumenBodega: objeto estructurado cuando FIN_REGISTRO + JSON se han detectado y parseado.
 * nuevaBodegaId / nuevaBodegaSlug: info de la bodega creada en BD (si se ha creado).
 * adminUsername / adminPassword: credenciales del usuario administrador creado para esa bodega.
 */
public class ChatResponseDto {

    private String reply;
    private ResumenBodegaDto resumenBodega;

    private Long nuevaBodegaId;
    private String nuevaBodegaSlug;

    private String adminUsername;
    private String adminPassword;

    public ChatResponseDto() {
    }

    public ChatResponseDto(String reply, ResumenBodegaDto resumenBodega) {
        this.reply = reply;
        this.resumenBodega = resumenBodega;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public ResumenBodegaDto getResumenBodega() {
        return resumenBodega;
    }

    public void setResumenBodega(ResumenBodegaDto resumenBodega) {
        this.resumenBodega = resumenBodega;
    }

    public Long getNuevaBodegaId() {
        return nuevaBodegaId;
    }

    public void setNuevaBodegaId(Long nuevaBodegaId) {
        this.nuevaBodegaId = nuevaBodegaId;
    }

    public String getNuevaBodegaSlug() {
        return nuevaBodegaSlug;
    }

    public void setNuevaBodegaSlug(String nuevaBodegaSlug) {
        this.nuevaBodegaSlug = nuevaBodegaSlug;
    }

    public String getAdminUsername() {
        return adminUsername;
    }

    public void setAdminUsername(String adminUsername) {
        this.adminUsername = adminUsername;
    }

    public String getAdminPassword() {
        return adminPassword;
    }

    public void setAdminPassword(String adminPassword) {
        this.adminPassword = adminPassword;
    }
}
