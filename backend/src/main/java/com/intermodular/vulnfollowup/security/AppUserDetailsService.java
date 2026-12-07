package com.intermodular.vulnfollowup.security;

import com.intermodular.vulnfollowup.entity.AppUser;
import com.intermodular.vulnfollowup.repository.AppUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Traductor entre nuestra BD y Spring Security.
// Spring no conoce AppUser: cuando alguien hace login, le pide a esta clase el usuario
// y recibe un UserDetails (nombre, hash de la contraseña y rol), que sí sabe usar.
// La comparación de la contraseña no se hace aquí: la hace Spring con el PasswordEncoder.
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final AppUserRepository appUserRepository;

    public AppUserDetailsService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        // El mensaje no se le enseña al cliente: Spring responde igual si falla el usuario o la contraseña,
        // para no dar pistas de qué usuarios existen.
        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        // roles("ADMIN") se guarda como "ROLE_ADMIN", que es el formato que usa Spring para los roles.
        return User.withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .roles(user.getRole().getName().name())
                .build();
    }
}
