package br.csi.avaliadordeprojetos.controller;

import br.csi.avaliadordeprojetos.infra.DadosErro;
import br.csi.avaliadordeprojetos.infra.security.TokenServiceJWT;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/login")
@Tag(name = "1. Autenticação", description = "Login e geração do token JWT")
public class AutenticacaoController {

    private final AuthenticationManager manager;
    private final TokenServiceJWT tokenServiceJWT;

    public AutenticacaoController(AuthenticationManager manager, TokenServiceJWT tokenServiceJWT) {
        this.manager = manager;
        this.tokenServiceJWT = tokenServiceJWT;
    }

    /* POST http://localhost:8081/avaliador-de-projetos/login */
    @PostMapping
    @SecurityRequirements // endpoint público: não exige token no Swagger
    @Operation(summary = "Faz login e devolve o token JWT",
            description = "Usuários de teste (senha 123456): admin@teste, professor@teste, aluno@teste")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login efetuado; use o token no header Authorization: Bearer <token>"),
            @ApiResponse(responseCode = "400", description = "Login ou senha em branco",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "401", description = "Usuário ou senha incorretos",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<DadosTokenJWT> efetuarLogin(@RequestBody @Valid DadosAutenticacao dados) {
        var credenciais = new UsernamePasswordAuthenticationToken(dados.login(), dados.senha());
        // se a senha estiver errada, lança BadCredentialsException -> 401 no TratadorDeErros
        Authentication autenticado = manager.authenticate(credenciais);

        User user = (User) autenticado.getPrincipal();
        String token = tokenServiceJWT.gerarToken(user);
        String perfil = user.getAuthorities().iterator().next().getAuthority();

        return ResponseEntity.ok(new DadosTokenJWT(token, "Bearer", user.getUsername(), perfil,
                tokenServiceJWT.getExpiracao(token)));
    }

    @Schema(description = "Credenciais de acesso")
    public record DadosAutenticacao(
            @NotBlank(message = "Login é obrigatório") @Schema(example = "admin@teste") String login,
            @NotBlank(message = "Senha é obrigatória") @Schema(example = "123456") String senha) {
    }

    @Schema(description = "Token de acesso")
    public record DadosTokenJWT(
            @Schema(example = "eyJhbGciOiJIUzI1NiJ9...") String token,
            @Schema(example = "Bearer") String tipo,
            @Schema(example = "admin@teste") String login,
            @Schema(example = "ROLE_ADMIN") String perfil,
            Instant expiraEm) {
    }
}
