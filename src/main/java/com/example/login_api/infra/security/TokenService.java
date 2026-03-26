package com.example.login_api.infra.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.example.login_api.domain.usuario.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.*;

@Service
public class TokenService {

    @Value("${api.security.token.secret}")
    private String secret;

    public String generateToken(Usuario usuario) {
        try{
            Algorithm algoritmo = Algorithm.HMAC256(secret);

            String token = JWT.create()
                    .withIssuer("login-api")
                    .withSubject(usuario.getEmail())
                    .withExpiresAt(this.getExpiracao())
                    .sign(algoritmo);

            return token;

        }catch (JWTCreationException e) {
            throw new RuntimeException("Erro ao tentar gerar token");
        }
    }

    public String validarToken(String token){
        try{
            Algorithm algoritmo = Algorithm.HMAC256(secret);
            return JWT.require(algoritmo)
                    .withIssuer("login-api")
                    .build()
                    .verify(token)
                    .getSubject();

        } catch (JWTVerificationException e){
            return null;
        }
    }

    private Instant getExpiracao() {
        return ZonedDateTime.now(ZoneId.of("America/Sao_Paulo"))
                .plusHours(2)
                .toInstant();
    }

}
