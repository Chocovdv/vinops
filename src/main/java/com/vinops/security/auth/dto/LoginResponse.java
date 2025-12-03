package com.vinops.security.auth.dto;

import com.vinops.usuarios.dto.UsuarioActualDto;

public class LoginResponse {

    private String token;
    private UsuarioActualDto user;

    public LoginResponse(String token, UsuarioActualDto user) {
        this.token = token;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public UsuarioActualDto getUser() {
        return user;
    }
}
