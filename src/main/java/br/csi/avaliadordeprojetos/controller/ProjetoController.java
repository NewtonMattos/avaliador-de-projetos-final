package br.csi.avaliadordeprojetos.controller;

import br.csi.avaliadordeprojetos.infra.DadosErro;
import br.csi.avaliadordeprojetos.model.aluno.DadosAluno;
import br.csi.avaliadordeprojetos.model.avaliacao.DadosAvaliacao;
import br.csi.avaliadordeprojetos.model.avaliacao.DadosResultadoProjeto;
import br.csi.avaliadordeprojetos.model.projeto.DadosCadastroProjeto;
import br.csi.avaliadordeprojetos.model.projeto.DadosDetalhamentoProjeto;
import br.csi.avaliadordeprojetos.model.projeto.DadosProjeto;
import br.csi.avaliadordeprojetos.service.ProjetoService;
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
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/projeto")
@Tag(name = "3. Projetos", description = "CRUD de projetos, integrantes, avaliações, resultado e ranking")
@ApiResponses({
        @ApiResponse(responseCode = "401", description = "Sem token ou token inválido/expirado",
                content = @Content(schema = @Schema(implementation = DadosErro.class))),
        @ApiResponse(responseCode = "403", description = "Perfil sem permissão para a operação",
                content = @Content(schema = @Schema(implementation = DadosErro.class)))
})
public class ProjetoController {

    private final ProjetoService service;

    public ProjetoController(ProjetoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista projetos (paginado)",
            description = "Filtros opcionais: ano, e ano + semestre. Ex.: ?ano=2026&semestre=2&page=0&size=10&sort=nome,asc")
    @ApiResponse(responseCode = "200", description = "Página de projetos")
    public ResponseEntity<Page<DadosProjeto>> listar(
            @Parameter(description = "Filtrar pelo ano", example = "2026") @RequestParam(required = false) Integer ano,
            @Parameter(description = "Filtrar pelo semestre (usado junto com o ano)", example = "2")
            @RequestParam(required = false) Integer semestre,
            @ParameterObject @PageableDefault(size = 10, sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(service.listar(ano, semestre, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalha um projeto", description = "Inclui os integrantes, a quantidade de avaliações e a média.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Projeto encontrado"),
            @ApiResponse(responseCode = "404", description = "Projeto não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<DadosDetalhamentoProjeto> detalhar(@PathVariable Long id) {
        return ResponseEntity.ok(service.detalhar(id));
    }

    @PostMapping
    @Operation(summary = "Cadastra um projeto (ADMIN ou PROFESSOR)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Projeto criado (header Location com a URL)"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "409", description = "Já existe projeto com esse nome no mesmo ano/semestre",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<DadosProjeto> cadastrar(@RequestBody @Valid DadosCadastroProjeto dados,
                                                  UriComponentsBuilder uriBuilder) {
        DadosProjeto projeto = service.cadastrar(dados);
        URI uri = uriBuilder.path("/projeto/{id}").buildAndExpand(projeto.id()).toUri();
        return ResponseEntity.created(uri).body(projeto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um projeto (ADMIN ou PROFESSOR)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Projeto atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "404", description = "Projeto não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "409", description = "Nome duplicado no mesmo ano/semestre",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<DadosProjeto> atualizar(@PathVariable Long id,
                                                  @RequestBody @Valid DadosCadastroProjeto dados) {
        return ResponseEntity.ok(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui um projeto (ADMIN ou PROFESSOR)",
            description = "Só é possível excluir projetos sem alunos e sem avaliações.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Projeto excluído"),
            @ApiResponse(responseCode = "404", description = "Projeto não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "409", description = "Projeto com alunos ou avaliações",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/alunos")
    @Operation(summary = "Lista os alunos de um projeto")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Integrantes do projeto"),
            @ApiResponse(responseCode = "404", description = "Projeto não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<List<DadosAluno>> alunos(@PathVariable Long id) {
        return ResponseEntity.ok(service.alunosDoProjeto(id));
    }

    @GetMapping("/{id}/avaliacoes")
    @Operation(summary = "Lista as avaliações de um projeto")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Avaliações do projeto, da mais recente para a mais antiga"),
            @ApiResponse(responseCode = "404", description = "Projeto não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<List<DadosAvaliacao>> avaliacoes(@PathVariable Long id) {
        return ResponseEntity.ok(service.avaliacoesDoProjeto(id));
    }

    @GetMapping("/{id}/resultado")
    @Operation(summary = "Resultado do projeto",
            description = "Média das notas finais e situação: APROVADO (média >= 7), REPROVADO ou SEM_AVALIACAO.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Resultado consolidado"),
            @ApiResponse(responseCode = "404", description = "Projeto não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<DadosResultadoProjeto> resultado(@PathVariable Long id) {
        return ResponseEntity.ok(service.resultado(id));
    }

    @GetMapping("/ranking")
    @Operation(summary = "Ranking dos projetos avaliados", description = "Ordenado pela média, da maior para a menor.")
    @ApiResponse(responseCode = "200", description = "Ranking")
    public ResponseEntity<List<DadosResultadoProjeto>> ranking(
            @Parameter(description = "Filtrar pelo ano", example = "2026") @RequestParam(required = false) Integer ano,
            @Parameter(description = "Filtrar pelo semestre", example = "2") @RequestParam(required = false) Integer semestre) {
        return ResponseEntity.ok(service.ranking(ano, semestre));
    }
}
