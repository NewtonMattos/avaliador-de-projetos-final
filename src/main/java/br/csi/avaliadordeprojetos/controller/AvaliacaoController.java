package br.csi.avaliadordeprojetos.controller;

import br.csi.avaliadordeprojetos.infra.DadosErro;
import br.csi.avaliadordeprojetos.model.avaliacao.DadosAtualizacaoAvaliacao;
import br.csi.avaliadordeprojetos.model.avaliacao.DadosAvaliacao;
import br.csi.avaliadordeprojetos.model.avaliacao.DadosCadastroAvaliacao;
import br.csi.avaliadordeprojetos.service.AvaliacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/avaliacao")
@Tag(name = "5. Avaliações", description = "Notas dadas pelos professores aos projetos")
@ApiResponses({
        @ApiResponse(responseCode = "401", description = "Sem token ou token inválido/expirado",
                content = @Content(schema = @Schema(implementation = DadosErro.class))),
        @ApiResponse(responseCode = "403", description = "Perfil sem permissão, ou avaliação de outro avaliador",
                content = @Content(schema = @Schema(implementation = DadosErro.class)))
})
public class AvaliacaoController {

    private final AvaliacaoService service;

    public AvaliacaoController(AvaliacaoService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Avalia um projeto (ADMIN ou PROFESSOR)",
            description = "O avaliador é o usuário do token. A nota final é a média dos quatro critérios.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Avaliação registrada (header Location com a URL)"),
            @ApiResponse(responseCode = "400", description = "Notas fora de 0 a 10 ou campos faltando",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "404", description = "Projeto não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "409", description = "Este avaliador já avaliou o projeto",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "422", description = "Projeto sem alunos não pode ser avaliado",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<DadosAvaliacao> avaliar(@RequestBody @Valid DadosCadastroAvaliacao dados,
                                                  @Parameter(hidden = true) @AuthenticationPrincipal UserDetails logado,
                                                  UriComponentsBuilder uriBuilder) {
        DadosAvaliacao avaliacao = service.avaliar(dados, logado.getUsername());
        URI uri = uriBuilder.path("/avaliacao/{id}").buildAndExpand(avaliacao.id()).toUri();
        return ResponseEntity.created(uri).body(avaliacao);
    }

    @GetMapping
    @Operation(summary = "Lista todas as avaliações (paginado)")
    @ApiResponse(responseCode = "200", description = "Página de avaliações")
    public ResponseEntity<Page<DadosAvaliacao>> listar(
            @ParameterObject @PageableDefault(size = 10, sort = "dataAvaliacao", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma avaliação pelo id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Avaliação encontrada"),
            @ApiResponse(responseCode = "404", description = "Avaliação não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<DadosAvaliacao> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscar(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Corrige as notas (só o autor ou um ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Avaliação atualizada e nota final recalculada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "404", description = "Avaliação não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<DadosAvaliacao> atualizar(@PathVariable Long id,
                                                    @RequestBody @Valid DadosAtualizacaoAvaliacao dados,
                                                    @Parameter(hidden = true) @AuthenticationPrincipal UserDetails logado) {
        return ResponseEntity.ok(service.atualizar(id, dados, logado.getUsername()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui uma avaliação (só o autor ou um ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Avaliação excluída"),
            @ApiResponse(responseCode = "404", description = "Avaliação não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<Void> excluir(@PathVariable Long id,
                                        @Parameter(hidden = true) @AuthenticationPrincipal UserDetails logado) {
        service.excluir(id, logado.getUsername());
        return ResponseEntity.noContent().build();
    }
}
