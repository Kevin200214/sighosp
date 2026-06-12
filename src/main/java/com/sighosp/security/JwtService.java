package com.sighosp.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Servicio para generación y validación de tokens JWT.
 * Sprint 1 – F-01, F-03, F-07 (Protección de rutas)
 */
@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    @Value("${sighosp.jwt.secret}")
    private String jwtSecret;

    @Value("${sighosp.jwt.expiration-ms}")
    private long jwtExpirationMs;

    /** Genera un token JWT para el usuario autenticado. Incluye el rol como claim. */
    public String generarToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        // Agregar el rol como claim adicional para que el frontend pueda leerlo
        var authorities = userDetails.getAuthorities();
        if (!authorities.isEmpty()) {
            claims.put("rol", authorities.iterator().next().getAuthority()
                    .replace("ROLE_", ""));
        }
        claims.put("nombre", userDetails.getUsername());
        return construirToken(claims, userDetails);
    }

    private String construirToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return Jwts.builder()
                .claims(extraClaims)
                .subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(getSigningKey())
                .compact();
    }

    /** Extrae el username (correo) del token. */
    public String extraerUsername(String token) {
        return extraerClaim(token, Claims::getSubject);
    }

    /** Valida el token contra el UserDetails. */
    public boolean esTokenValido(String token, UserDetails userDetails) {
        final String username = extraerUsername(token);
        return username.equals(userDetails.getUsername()) && !estaExpirado(token);
    }

    private boolean estaExpirado(String token) {
        return extraerExpiracion(token).before(new Date());
    }

    private Date extraerExpiracion(String token) {
        return extraerClaim(token, Claims::getExpiration);
    }

    public <T> T extraerClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extraerTodosClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extraerTodosClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSigningKey() {
        // Codificar el secret en Base64 si no lo está
        try {
            byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
            return Keys.hmacShaKeyFor(keyBytes);
        } catch (Exception e) {
            // Si no es Base64 válido, usar los bytes directamente
            return Keys.hmacShaKeyFor(jwtSecret.getBytes());
        }
    }
}
