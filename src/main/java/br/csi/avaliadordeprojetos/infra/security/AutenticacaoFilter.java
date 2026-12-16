package br.csi.avaliadordeprojetos.infra.security;

import br.csi.avaliadordeprojetos.service.AutenticacaoService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/*
    Filtro executado UMA vez por requisição (Aula 03):
    lê o header "Authorization: Bearer <token>", valida o token e coloca
    o usuário no SecurityContext. Sem token (ou token inválido) a requisição
    segue sem autenticação e o SecurityConfig responde 401.
*/
@Component
public class AutenticacaoFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(AutenticacaoFilter.class);

    private final TokenServiceJWT tokenServiceJWT;
    private final AutenticacaoService autenticacaoService;

    public AutenticacaoFilter(TokenServiceJWT tokenServiceJWT, AutenticacaoService autenticacaoService) {
        this.tokenServiceJWT = tokenServiceJWT;
        this.autenticacaoService = autenticacaoService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String tokenJWT = recuperarToken(request);

        if (tokenJWT != null) {
            try {
                String login = tokenServiceJWT.getSubject(tokenJWT);
                UserDetails userDetails = autenticacaoService.loadUserByUsername(login);

                var authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (RuntimeException e) {
                // token inválido/expirado ou usuário excluído: segue sem autenticar (-> 401)
                log.debug("Token rejeitado: {}", e.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }

    private String recuperarToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7).trim();
        }
        return null;
    }
}
