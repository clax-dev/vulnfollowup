package com.intermodular.vulnfollowup.controller;

import com.intermodular.vulnfollowup.dto.auth.LoginRequest;
import com.intermodular.vulnfollowup.dto.auth.LoginResponse;
import com.intermodular.vulnfollowup.security.TokenService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Login: POST /api/auth/login. Es el único endpoint abierto sin token.
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AuthController(AuthenticationManager authenticationManager, TokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    // Si el usuario o la contraseña no son correctos, authenticate() lanza una excepción y la respuesta es 401,
    // la misma en los dos casos para no dar pistas de qué usuarios existen.
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));

        return tokenService.issue(authentication);
    }
}
