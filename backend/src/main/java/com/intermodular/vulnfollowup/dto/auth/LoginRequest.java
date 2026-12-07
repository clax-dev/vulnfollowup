package com.intermodular.vulnfollowup.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank @Size(max = 50)
        String username,
        @NotBlank @Size(max = 72)
        String password) {

    // El toString() automático del record imprimiría la contraseña EN CLARO en los logs
    // (aquí todavía no está hasheada: el hash se compara después, en el service).
    @Override
    public String toString() {
        return "LoginRequest[username=" + username + ", password=***]";
    }
}
