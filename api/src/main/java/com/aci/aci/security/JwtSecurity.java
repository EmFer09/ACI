package com.aci.aci.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtSecurity {

    // recupera la clave secret de local properties
    @Value("${jwt.secret}")
    private String secret;

    private SecretKey key;

    @jakarta.annotation.PostConstruct
    // decodifica l clave y la convierte a clave criptográfica
    public void init() {
        key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    public String generarToken(Integer userId) {
        long ahora = System.currentTimeMillis();

        return Jwts.builder()
                // guarda el user_id que ha iniciado sesión
                .subject(userId.toString())
                .issuedAt(new Date(ahora)) // cuándo se creó el token
                .expiration(new Date(ahora + 86400000)) // caduca a las 24hs
                .signWith(key) // firma el token para que no se pueda modificar sin validar
                .compact();
    }

    public boolean validarToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);

            return true;
        } catch (Exception e) {
            // si el token se ha modificado no lo valida
            return false;
        }
    }

    public Integer getUserIdFromToken(String token) {
        String userId = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();

        return Integer.parseInt(userId);
    }
}
