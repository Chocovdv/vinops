package com.vinops.security.jwt;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

/**
 * Servicio para generar y validar tokens JWT en VinOps.
 * Muy inspirado en la demo de seguridad del profesor, pero adaptado a tu proyecto.
 */
@Service
public class JwtService {

    // Clave secreta para firmar el token.
    // Para un TFG la podemos dejar aquí fija. En producción lo ideal es sacarla a configuración.
    private static final String SECRET = "estaEsMiClaveSuperSecretaParaVinOps_TFG_2025";

    // Duración del token en milisegundos (aquí: 1 hora)
    private static final long EXPIRATION_MS = 60 * 60 * 1000L;

    /**
     * Construye la clave de firma a partir del SECRET.
     * Usamos HS256 (clave simétrica) como en la demo.
     */
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Genera un token JWT para un usuario y sus roles.
     *
     * @param username nombre de usuario (irá en el "subject" del token)
     * @param roles lista de roles, ej: ["ADMIN"] o ["OPERARIO"]
     * @return token JWT como String
     */
    public String generateToken(String username, List<String> roles) {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + EXPIRATION_MS);

        return Jwts.builder()
                // "sub" → subject: a quién pertenece el token (el username)
                .setSubject(username)
                // fecha de emisión
                .setIssuedAt(ahora)
                // fecha de expiración
                .setExpiration(expiracion)
                // claim con los roles del usuario
                .claim("roles", roles)
                // firma con HS256 y nuestra clave secreta
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Valida un token JWT.
     * - Comprueba firma y expiración.
     * - Si es válido, devuelve los Claims.
     * - Si no, lanza JwtException.
     */
    public Jws<Claims> validateToken(String token) throws JwtException {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token);
    }

    /**
     * Extrae el username (subject) de un token.
     * Lanza JwtException si el token no es válido.
     */
    public String extractUsername(String token) throws JwtException {
        return validateToken(token).getBody().getSubject();
    }

    /**
     * Extrae la lista de roles (claim "roles") del token.
     */
    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) throws JwtException {
        Object roles = validateToken(token).getBody().get("roles");
        if (roles instanceof List<?>) {
            return (List<String>) roles;
        }
        return List.of();
    }
}
