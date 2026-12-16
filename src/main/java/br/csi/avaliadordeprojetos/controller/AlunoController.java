package br.csi.avaliadordeprojetos.controller;

import br.csi.avaliadordeprojetos.infra.DadosErro;
import br.csi.avaliadordeprojetos.model.aluno.DadosAluno;
import br.csi.avaliadordeprojetos.model.aluno.DadosCadastroAluno;
import br.csi.avaliadordeprojetos.model.aluno.DadosVinculoProjeto;
import br.csi.avaliadordeprojetos.service.AlunoService;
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
import java.util.UUID;

@RestController
@RequestMapping("/aluno")
@Tag(name = "4. Alunos", description = "CRUD de alunos e vínculo com projetos")
@ApiResponses({
        @ApiResponse(responseCode = "401", description = "Sem token ou token inválido/expirado",
                content = @Content(schema = @Schema(implementation = DadosErro.class))),
        @ApiResponse(responseCode = "403", description = "Perfil sem permissão para a operação",
                content = @Content(schema = @Schema(implementation = DadosErro.class)))
})
public class AlunoController {

    private final AlunoService service;

    public AlunoController(AlunoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista alunos (paginado)", description = "Filtro opcional por parte do nome. Ex.: ?nome=pie&page=0&size=10")
    @ApiResponse(responseCode = "200", description = "Página de alunos")
    public ResponseEntity<Page<DadosAluno>> listar(
            @Parameter(description = "Parte do nome", example = "pie") @RequestParam(required = false) String nome,
            @ParameterObject @PageableDefault(size = 10, sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(service.listar(nome, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um aluno pelo id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aluno encontrado"),
            @ApiResponse(responseCode = "404", description = "Aluno não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<DadosAluno> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscar(id));
    }

    @GetMapping("/uuid/{uuid}")
    @Operation(summary = "Busca um aluno pelo uuid (identificador público)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aluno encontrado"),
            @ApiResponse(responseCode = "400", description = "UUID em formato inválido",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "404", description = "Aluno não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<DadosAluno> buscarPorUuid(@PathVariable UUID uuid) {
        return ResponseEntity.ok(service.buscarPorUuid(uuid));
    }

    @PostMapping
    @Operation(summary = "Cadastra um aluno (ADMIN ou PROFESSOR)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Aluno criado (header Location com a URL)"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "409", description = "Matrícula ou e-mail já cadastrados",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<DadosAluno> cadastrar(@RequestBody @Valid DadosCadastroAluno dados,
                                                UriComponentsBuilder uriBuilder) {
        DadosAluno aluno = service.cadastrar(dados);
        URI uri = uriBuilder.path("/aluno/{id}").buildAndExpand(aluno.id()).toUri();
        return ResponseEntity.created(uri).body(aluno);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um aluno (ADMIN ou PROFESSOR)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aluno atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "404", description = "Aluno não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "409", description = "Matrícula ou e-mail de outro aluno",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<DadosAluno> atualizar(@PathVariable Long id, @RequestBody @Valid DadosCadastroAluno dados) {
        return ResponseEntity.ok(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui um aluno (ADMIN ou PROFESSOR)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Aluno excluído"),
            @ApiResponse(responseCode = "404", description = "Aluno não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/projeto")
    @Operation(summary = "Vincula o aluno a um projeto (ADMIN ou PROFESSOR)",
            description = "Se o aluno já estiver em outro projeto, ele é transferido. Máximo de 5 alunos por projeto.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aluno vinculado"),
            @ApiResponse(responseCode = "404", description = "Aluno ou projeto não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "422", description = "Aluno já está no projeto, ou projeto lotado",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<DadosAluno> vincularProjeto(@PathVariable Long id,
                                                      @RequestBody @Valid DadosVinculoProjeto dados) {
        return ResponseEntity.ok(service.vincularProjeto(id, dados.projetoId()));
    }

    @DeleteMapping("/{id}/projeto")
    @Operation(summary = "Remove o aluno do projeto (ADMIN ou PROFESSOR)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aluno desvinculado"),
            @ApiResponse(responseCode = "404", description = "Aluno não existe",
                    content = @Content(schema = @Schema(implementation = DadosErro.class))),
            @ApiResponse(responseCode = "422", description = "Aluno não tem projeto",
                    content = @Content(schema = @Schema(implementation = DadosErro.class)))
    })
    public ResponseEntity<DadosAluno> desvincularProjeto(@PathVariable Long id) {
        return ResponseEntity.ok(service.desvincularProjeto(id));
    }
}
