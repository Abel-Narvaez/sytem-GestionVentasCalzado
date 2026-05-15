package com.calzadosdlopez.calzados_api.infrastructure.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration-ms}")
    private long expirationMs;

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Extrae el JTI del token — lo necesitamos para la blacklist
    public String extractJti(String token) {
        return extractClaim(token, Claims::getId);
    }

    // Extrae la fecha de expiración como Instant
    // Usamos Instant en lugar de Date porque TokenRevocado usa Instant
    public Instant extractExpiracion(String token) {
        Date expiracion = extractClaim(token, Claims::getExpiration);
        return expiracion.toInstant();
    }

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", userDetails.getAuthorities()
                .stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse(""));

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userDetails.getUsername())
                // UUID garantiza que cada token tiene un ID único e irrepetible
                // Incluso si el mismo usuario hace login dos veces, los JTIs son distintos
                .setId(UUID.randomUUID().toString())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (
                // El token pertenece al usuario correcto
                username.equals(userDetails.getUsername())
                        // El token no ha expirado
                        && !isTokenExpired(token)
                        // El usuario está habilitado en la BD
                        // Esta es la verificación que faltaba — si el ADMIN inhabilita
                        // al usuario, isEnabled() retorna false y el token queda inválido
                        // automáticamente en la próxima request, sin necesidad de blacklist
                        && userDetails.isEnabled()
        );
    }

    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claimsResolver.apply(claims);
    }

    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}