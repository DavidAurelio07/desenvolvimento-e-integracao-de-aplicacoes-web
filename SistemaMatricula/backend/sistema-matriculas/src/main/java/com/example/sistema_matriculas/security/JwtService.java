package com.example.sistema_matriculas.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Geracao e validacao de tokens JWT usados na autenticacao.
 */
@Service
public class JwtService {

    private final SecretKey chave;
    private final long validadeMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms:86400000}") long validadeMs) {
        this.chave = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.validadeMs = validadeMs;
    }

    public String gerarToken(String login, String papel) {
        Date agora = new Date();
        Date expiracao = new Date(agora.getTime() + validadeMs);
        return Jwts.builder()
                .subject(login)
                .claim("papel", papel)
                .issuedAt(agora)
                .expiration(expiracao)
                .signWith(chave)
                .compact();
    }

    public String extrairLogin(String token) {
        return parse(token).getSubject();
    }

    public boolean tokenValido(String token) {
        try {
            parse(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(chave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
