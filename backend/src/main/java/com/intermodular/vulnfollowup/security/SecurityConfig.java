package com.intermodular.vulnfollowup.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.List;

// Configuración de seguridad:
// - Autenticación: el login comprueba usuario y contraseña (BCrypt) y devuelve un JWT firmado.
// - En cada petición se valida el JWT (firma, caducidad y emisor): si falta o no vale, 401.
// - Autorización: las reglas por rol están todas aquí, copiadas de docs/api/FUNCIONALIDADES.md. Si no se cumplen, 403.
@Configuration
public class SecurityConfig {

    private static final String ISSUER = "vulnfollowup";

    // Qué peticiones pasan y cuáles no. Spring prueba las reglas en orden y se queda con la primera que encaja.
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           JwtAuthenticationConverter jwtAuthenticationConverter) throws Exception {
        http
                // CORS: deja que el cliente web (otro puerto = otro origen) llame a la API. Configuración abajo.
                .cors(Customizer.withDefaults())
                // Sin CSRF: ese ataque aprovecha que el navegador manda las cookies solo.
                // El token va en una cabecera que el cliente pone a mano, así que no aplica.
                .csrf(csrf -> csrf.disable())
                // Sin sesión en el servidor: quién eres viaja dentro del token en cada petición.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // El login tiene que estar abierto: es donde se consigue el token.
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        // Cuando algo falla, Spring reenvía internamente la petición a /error para montar la respuesta.
                        // Si ese reenvío se bloqueara, un 400 (dato mal) acabaría saliendo como 401.
                        // Solo deja pasar los reenvíos de error, no a quien pida /error directamente.
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        // Proveedores: solo ADMIN los registra y edita.
                        .requestMatchers(HttpMethod.POST, "/api/providers").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/providers/**").hasRole("ADMIN")
                        // Consultar: todos los roles.
                        .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole("ADMIN", "ANALYST", "VIEWER")
                        // Cualquier otra operación de la API modifica algo (POST, PUT, PATCH): ADMIN y ANALYST.
                        // VIEWER se queda fuera con 403.
                        .requestMatchers("/api/**").hasAnyRole("ADMIN", "ANALYST")
                        // Lo que no sea de la API no existe en este backend: se rechaza.
                        .anyRequest().denyAll())
                // Cada petición trae "Authorization: Bearer <token>": Spring lo valida con el JwtDecoder de abajo.
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)));

        return http.build();
    }

    // El navegador bloquea las peticiones de una web a un servidor de otro origen (otro puerto cuenta como otro origen),
    // salvo que el servidor diga que las acepta. Aquí se dice qué orígenes aceptamos: los de cors.allowed-origins.
    // A la app Android no le afecta: CORS es una protección del navegador.
    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${cors.allowed-origins}") List<String> allowedOrigins) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    // Lee el rol del token. TokenService lo guarda en el claim "role" como "ADMIN";
    // Spring necesita "ROLE_ADMIN" para que funcione hasRole("ADMIN").
    // El nombre del usuario sale del claim "sub", así que authentication.getName() devuelve el username.
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter rolesConverter = new JwtGrantedAuthoritiesConverter();
        rolesConverter.setAuthoritiesClaimName("role");
        rolesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(rolesConverter);
        return converter;
    }

    // Comprueba usuario y contraseña en el login: busca el usuario con AppUserDetailsService
    // y compara la contraseña con su hash usando BCrypt.
    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService userDetailsService,
                                                       PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    // BCrypt: cada hash lleva su propio salt aleatorio, así dos usuarios con la misma contraseña
    // tienen hashes distintos. Además es lento a propósito, para que probar contraseñas por fuerza bruta cueste.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Firma los tokens con HS256: la misma clave secreta sirve para firmar (aquí) y para comprobar (decoder).
    // El secreto sale de application-local.properties, que no se sube a git.
    @Bean
    public JwtEncoder jwtEncoder(@Value("${jwt.secret}") String secret) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(secretKey(secret)));
    }

    // Comprueba cada token que llega: que la firma es nuestra (nadie lo ha modificado),
    // que no ha caducado y que lo emitió este backend.
    @Bean
    public JwtDecoder jwtDecoder(@Value("${jwt.secret}") String secret) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKey(secret))
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
        return decoder;
    }

    private SecretKey secretKey(String secret) {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }
}
