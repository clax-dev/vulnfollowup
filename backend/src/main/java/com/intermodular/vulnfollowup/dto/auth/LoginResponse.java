package com.intermodular.vulnfollowup.dto.auth;

import com.intermodular.vulnfollowup.entity.RoleName;

public record LoginResponse(
        String token,
        String tokenType,
        String username,
        RoleName role) {

    // El toString() automático del record imprimiría el token completo en los logs.
    @Override
    public String toString() {
        return "LoginResponse[username=" + username + ", role=" + role + ", token=***]";
    }
}
