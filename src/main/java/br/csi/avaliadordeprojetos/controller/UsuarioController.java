package br.csi.avaliadordeprojetos.controller;

import br.csi.avaliadordeprojetos.infra.DadosErro;
import br.csi.avaliadordeprojetos.model.usuario.DadosAtualizacaoUsuario;
import br.csi.avaliadordeprojetos.model.usuario.DadosCadastroUsuario;
import br.csi.avaliadordeprojetos.model.usuario.DadosUsuario;
import br.csi.avaliadordeprojetos.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/usuario")
@Tag(name = "2. Usuários", description = "Gerenciamento de usuários (somente ROLE_ADMIN, exceto /usuario/me)")
@ApiResponses({
        @ApiResponse(responseCode = "401", description = "Sem token ou token inválido/expirado",
                content = @Content(schema = @Schema(implementation = DadosErro.class))),
        @ApiResponse(responseCode = "403", description = "Usuário sem perfil ROLE_ADMIN",
                content = @Content(schema = @Schema(implementation = DadosErro.class)))
})
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping("/me")
    @Operation(summary = "Dados do usuário logado (qualquer perfil)")
    @ApiResponse(responseCode = "200", description = "Usuário dono do token")
    public ResponseEntity<DadosUsuario> eu(@Parameter(hidden = true) @AuthenticationPrincipal UserDetails logado) {
        return ResponseEntity.ok(service.buscarPorLogin(logado.getUsername()));
    }

    @PostMapping
    @Operation(summary = "Cadastra um usuário", description = "A senha é gravada criptografada com BCrypt.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuário criado (header Location com a URL)"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "409", description = "Login já cadastrado",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<DadosUsuario> cadastrar(@RequestBody @Valid DadosCadastroUsuario dados,
                                                  UriComponentsBuilder uriBuilder) {
        DadosUsuario usuario = service.cadastrar(dados);
        URI uri = uriBuilder.path("/usuario/{id}").buildAndExpand(usuario.id()).toUri();
        return ResponseEntity.created(uri).body(usuario);
    }

    @GetMapping
    @Operation(summary = "Lista os usuários")
    @ApiResponse(responseCode = "200", description = "Lista de usuários (sem senha)")
    public ResponseEntity<List<DadosUsuario>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um usuário pelo id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuário não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<DadosUsuario> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscar(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza nome, senha e/ou perfil", description = "Só os campos enviados são alterados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<DadosUsuario> atualizar(@PathVariable Long id,
                                                  @RequestBody @Valid DadosAtualizacaoUsuario dados) {
        return ResponseEntity.ok(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui um usuário")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Usuário excluído"),
            @ApiResponse(responseCode = "404", description = "Usuário não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "409", description = "Usuário já fez avaliações",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "422", description = "Tentativa de excluir o próprio usuário",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<Void> excluir(@PathVariable Long id,
                                        @Parameter(hidden = true) @AuthenticationPrincipal UserDetails logado) {
        service.excluir(id, logado.getUsername());
        return ResponseEntity.noContent().build();
    }
}
