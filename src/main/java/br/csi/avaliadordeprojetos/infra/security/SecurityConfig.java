package br.csi.avaliadordeprojetos.infra.security;

import br.csi.avaliadordeprojetos.infra.DadosErro;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

/*
    Aula 03 - Spring Security + JWT

    Quem pode o quê:
    | Rota                                   | Perfis                    |
    |----------------------------------------|---------------------------|
    | POST /login, Swagger                   | público                   |
    | GET  /usuario/me                       | qualquer usuário logado   |
    | /usuario/**                            | ADMIN                     |
    | GET  /projeto/**, /aluno/**, /avaliacao/** | qualquer usuário logado |
    | POST/PUT/DELETE em projeto e aluno     | ADMIN, PROFESSOR          |
    | POST/PUT/DELETE em avaliação           | ADMIN, PROFESSOR (+ dono) |
*/
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String ADMIN = "ROLE_ADMIN";
    private static final String PROFESSOR = "ROLE_PROFESSOR";

    private final AutenticacaoFilter autenticacaoFilter;
    private final ObjectMapper objectMapper;

    public SecurityConfig(AutenticacaoFilter autenticacaoFilter, ObjectMapper objectMapper) {
        this.autenticacaoFilter = autenticacaoFilter;
        this.objectMapper = objectMapper;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                // API REST stateless com token: não usa sessão nem CSRF
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // públicos
                        .requestMatchers(HttpMethod.POST, "/login").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/api-docs/**").permitAll()
                        .requestMatchers("/error").permitAll()

                        // usuários
                        .requestMatchers(HttpMethod.GET, "/usuario/me").authenticated()
                        .requestMatchers("/usuario", "/usuario/**").hasAuthority(ADMIN)

                        // leitura liberada para qualquer perfil logado
                        .requestMatchers(HttpMethod.GET, "/projeto/**", "/aluno/**", "/avaliacao/**").authenticated()

                        // escrita só para ADMIN e PROFESSOR
                        .requestMatchers("/projeto/**", "/aluno/**", "/avaliacao/**").hasAnyAuthority(ADMIN, PROFESSOR)

                        .anyRequest().authenticated())
                // respostas 401 e 403 no mesmo formato JSON dos outros erros
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, e) -> escreverErro(req, res, HttpStatus.UNAUTHORIZED,
                                "Token ausente, inválido ou expirado. Faça POST /login e envie Authorization: Bearer <token>"))
                        .accessDeniedHandler((req, res, e) -> escreverErro(req, res, HttpStatus.FORBIDDEN,
                                "Seu perfil não tem permissão para esta operação")))
                .addFilterBefore(autenticacaoFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private void escreverErro(HttpServletRequest request, HttpServletResponse response,
                              HttpStatus status, String mensagem) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(), new DadosErro(status, mensagem, request.getRequestURI()));
    }
}
