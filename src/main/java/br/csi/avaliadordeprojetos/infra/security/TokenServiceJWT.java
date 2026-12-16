package br.csi.avaliadordeprojetos.infra.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/*
    Aula 03: geração e validação do token JWT (biblioteca com.auth0:java-jwt).
    A chave e a validade vêm do application.properties / variáveis de ambiente.
*/
@Service
public class TokenServiceJWT {

    private static final String ISSUER = "API Avaliador de Projetos";

    private final Algorithm algorithm;
    private final Duration validade;

    public TokenServiceJWT(@Value("${api.security.token.secret}") String secret,
                           @Value("${api.security.token.expiracao-horas:2}") long horas) {
        this.algorithm = Algorithm.HMAC256(secret);
        this.validade = Duration.ofHours(horas);
    }

    public String gerarToken(User user) {
        try {
            return JWT.create()
                    .withIssuer(ISSUER)
                    .withSubject(user.getUsername())
                    .withClaim("ROLE", user.getAuthorities().iterator().next().getAuthority())
                    .withIssuedAt(Instant.now())
                    .withExpiresAt(Instant.now().plus(validade))
                    .sign(algorithm);
        } catch (JWTCreationException e) {
            throw new IllegalStateException("Erro ao gerar o token JWT", e);
        }
    }

    // valida assinatura, emissor e validade; devolve o login (subject)
    public String getSubject(String token) {
        try {
            return JWT.require(algorithm)
                    .withIssuer(ISSUER)
                    .build()
                    .verify(token)
                    .getSubject();
        } catch (JWTVerificationException e) {
            throw new TokenInvalidoException("Token JWT inválido ou expirado");
        }
    }

    public Instant getExpiracao(String token) {
        return JWT.decode(token).getExpiresAtAsInstant();
    }

    public static class TokenInvalidoException extends RuntimeException {
        public TokenInvalidoException(String mensagem) {
            super(mensagem);
        }
    }
}
