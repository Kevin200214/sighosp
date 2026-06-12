package com.sighosp.config;

import com.sighosp.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuración de Spring Security para SIGHOSP.
 *
 * Sprint 1:
 * - F-03: Autenticación con roles (RBAC) – cada rol accede a rutas distintas.
 * - F-07: Protección de rutas – las rutas internas requieren JWT válido.
 *
 * Rutas públicas (sin autenticación):
 *   POST /api/auth/login
 *   POST /api/auth/registro
 *   GET  /api/auth/roles (consultar roles disponibles)
 *   GET  /h2-console/** (solo desarrollo)
 *   GET  /actuator/health
 *
 * Rutas protegidas (requieren JWT + rol específico):
 *   /api/dashboard/paciente   → PACIENTE
 *   /api/dashboard/medico     → MEDICO
 *   /api/dashboard/enfermero  → ENFERMERO
 *   /api/dashboard/admin      → ADMINISTRATIVO, ADMINISTRADOR
 *   /api/usuarios/**          → ADMINISTRADOR
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    public SecurityConfig(@Lazy JwtAuthenticationFilter jwtAuthFilter,
                          UserDetailsService userDetailsService,
                          PasswordEncoder passwordEncoder) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Deshabilitar CSRF (usamos JWT, no cookies de sesión)
            .csrf(AbstractHttpConfigurer::disable)

            // Configurar CORS
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // Gestión de sesiones: STATELESS (JWT, no sesiones en servidor)
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Reglas de autorización (F-07: Protección de rutas)
            .authorizeHttpRequests(auth -> auth
                // Recursos estáticos (HTML/CSS/JS del frontend)
                .requestMatchers("/", "/index.html", "/login.html", "/registro.html",
                                 "/sin-acceso.html", "/css/**", "/js/**",
                                 "/favicon.ico",
                                 "/dashboard-paciente.html", "/dashboard-medico.html",
                                 "/agendar-cita.html", "/mis-citas.html",
                                 "/agenda-medico.html", "/detalle-cita.html",
                                 "/disponibilidad-medico.html",
                                 "/hce-medico.html", "/consulta-medica.html",
                                 "/signos-vitales.html", "/prescripcion.html",
                                 "/mi-hce.html", "/mis-prescripciones.html",
                                 "/alertas-clinicas.html",
                                 "/mis-resultados-laboratorio.html",
                                 "/*.html").permitAll()

                // Rutas públicas API
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/registro").permitAll()
                .requestMatchers(HttpMethod.GET,
                        "/api/auth/roles",
                        "/api/citas/medicos",
                        "/api/citas/especialidades",
                        "/api/citas/slots",
                        "/api/hce/cie10").permitAll()

                // H2 Console (solo desarrollo)
                .requestMatchers("/h2-console/**").permitAll()

                // Actuator health (monitoreo)
                .requestMatchers("/actuator/health").permitAll()

                // Dashboard Paciente – solo PACIENTE (F-04)
                .requestMatchers("/api/dashboard/paciente/**")
                    .hasRole("PACIENTE")

                // Dashboard Médico – solo MEDICO (F-05)
                .requestMatchers("/api/dashboard/medico/**")
                    .hasRole("MEDICO")

                // Dashboard Enfermero
                .requestMatchers("/api/dashboard/enfermero/**")
                    .hasRole("ENFERMERO")

                // Dashboard Administrativo
                .requestMatchers("/api/dashboard/administrativo/**")
                    .hasAnyRole("ADMINISTRATIVO", "ADMINISTRADOR")

                // Gestión de usuarios – solo ADMINISTRADOR
                .requestMatchers("/api/usuarios/**")
                    .hasRole("ADMINISTRADOR")

                // Perfil propio – cualquier usuario autenticado
                .requestMatchers("/api/auth/perfil/**")
                    .authenticated()

                // Sprint 4: Búsqueda de pacientes – médicos, enfermeros, admin, farmacéuticos
                .requestMatchers("/api/pacientes/**")
                    .hasAnyRole("MEDICO","ENFERMERO","ADMINISTRATIVO","ADMINISTRADOR","FARMACEUTICO")

                // Sprint 4: Telemedicina – médicos y pacientes
                .requestMatchers("/api/telemedicina/**")
                    .hasAnyRole("MEDICO", "PACIENTE", "ADMINISTRADOR")

                // Sprint 4: Laboratorio – solo LABORATORISTA puede registrar resultados (F-28)
                .requestMatchers(HttpMethod.PUT, "/api/laboratorio/resultados/**")
                    .hasAnyRole("LABORATORISTA", "ADMINISTRADOR")

                // Sprint 4: Laboratorio – solo MEDICO puede crear órdenes (F-27)
                .requestMatchers(HttpMethod.POST, "/api/laboratorio/ordenes")
                    .hasAnyRole("MEDICO", "ADMINISTRADOR")

                // Sprint 4: Laboratorio – lectura permitida a roles autorizados
                .requestMatchers(HttpMethod.GET, "/api/laboratorio/**")
                    .hasAnyRole("MEDICO", "LABORATORISTA", "PACIENTE", "ENFERMERO", "ADMINISTRADOR")

                // Sprint 4: Farmacia – farmacéuticos, médicos, administradores
                .requestMatchers("/api/farmacia/**")
                    .hasAnyRole("FARMACEUTICO", "MEDICO", "ADMINISTRADOR")

                // Sprint 5: Facturación – generar/pagar/anular solo personal autorizado;
                //           ver factura propia permitido a cualquier autenticado (el servicio verifica propiedad)
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/facturacion/generar")
                    .hasAnyRole("MEDICO", "ADMINISTRATIVO", "ADMINISTRADOR")
                .requestMatchers(org.springframework.http.HttpMethod.PUT,
                        "/api/facturacion/*/pagar", "/api/facturacion/*/anular")
                    .hasAnyRole("ADMINISTRATIVO", "ADMINISTRADOR")
                .requestMatchers("/api/facturacion/admin/**")
                    .hasAnyRole("ADMINISTRATIVO", "ADMINISTRADOR")
                .requestMatchers("/api/facturacion/enfermeria/**")
                    .hasAnyRole("ENFERMERO", "MEDICO", "ADMINISTRADOR")
                .requestMatchers("/api/facturacion/mis-facturas")
                    .hasRole("PACIENTE")
                .requestMatchers("/api/facturacion/paciente/**")
                    .hasAnyRole("MEDICO", "ADMINISTRATIVO", "ADMINISTRADOR")

                // Sprint 5: Perfil de usuario – cualquier autenticado (cada uno solo puede
                //           editar su propio perfil; el servicio usa el ID del token)
                .requestMatchers("/api/usuario/perfil").authenticated()

                // Todo lo demás requiere autenticación
                .anyRequest().authenticated()
            )

            // Agregar filtro JWT antes del filtro de autenticación por username/password
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)

            // Necesario para que H2 Console funcione en frames (solo desarrollo)
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    /** CORS: permite solicitudes desde el frontend React/Vue en desarrollo. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of(
            "http://localhost:3000",  // React (Create React App)
            "http://localhost:5173",  // Vite (React/Vue)
            "http://localhost:4200",  // Angular
            "https://*.up.railway.app", // Railway producción
            "https://*.railway.app"
        ));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Requested-With"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
