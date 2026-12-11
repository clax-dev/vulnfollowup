package com.intermodular.vulnfollowup.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank @Size(max = 50) String username,
        @NotBlank @Size(min = 8, max = 72) String password) {

    // Igual que en LoginRequest: la contraseña llega en claro y no debe acabar en los logs.
    @Override
    public String toString() {
        return "UserRequest[username=" + username + ", password=***]";
    }
}
