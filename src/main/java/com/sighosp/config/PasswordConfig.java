package com.sighosp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configuración de beans de seguridad que deben estar disponibles
 * antes que SecurityConfig para evitar dependencias circulares.
 *
 * IMPORTANTE: PasswordEncoder aquí (NO en SecurityConfig) porque:
 * SecurityConfig → UsuarioService → PasswordEncoder → SecurityConfig  ← ciclo
 * Extrayéndolo aquí se rompe ese ciclo.
 */
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
