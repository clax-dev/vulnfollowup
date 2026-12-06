package com.intermodular.vulnfollowup.security;

import com.intermodular.vulnfollowup.dto.auth.LoginResponse;
import com.intermodular.vulnfollowup.entity.RoleName;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

// Crea el JWT de un usuario que ya ha pasado el login.
// No comprueba contraseñas (eso lo hace el AuthenticationManager): solo firma quién es y qué rol tiene.
@Service
public class TokenService {

    private static final String ROLE_PREFIX = "ROLE_";

    private final JwtEncoder jwtEncoder;
    private final long expirationMinutes;

    public TokenService(JwtEncoder jwtEncoder,
                        @Value("${jwt.expiration-minutes}") long expirationMinutes) {
        this.jwtEncoder = jwtEncoder;
        this.expirationMinutes = expirationMinutes;
    }

    public LoginResponse issue(Authentication authentication) {
        String username = authentication.getName();

        // Spring guarda el rol como "ROLE_ADMIN"; al token y al cliente les basta con "ADMIN".
        // Cada usuario tiene un solo rol (users.tipo_rol), así que hay una sola autoridad.
        String role = authentication.getAuthorities().iterator().next()
                .getAuthority()
                .substring(ROLE_PREFIX.length());

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("vulnfollowup")                                  // quién lo emite (el decoder lo comprueba)
                .subject(username)                                       // para quién es
                .issuedAt(now)                                           // cuándo se creó
                .expiresAt(now.plus(expirationMinutes, ChronoUnit.MINUTES)) // cuándo deja de valer
                .claim("role", role)
                .build();

        // Hay que decir el algoritmo: sin esto, Nimbus espera una clave RSA y falla con la clave secreta.
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new LoginResponse(token, "Bearer", expirationMinutes * 60, username, RoleName.valueOf(role));
    }
}
