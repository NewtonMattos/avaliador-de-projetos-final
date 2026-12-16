package br.csi.avaliadordeprojetos.infra;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;

/*
    Formato ÚNICO de erro da API: todo erro (400, 401, 403, 404, 409, 422)
    sai com este corpo, o que facilita para quem consome a API.
*/
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Corpo padrão de erro da API")
public record DadosErro(
        @Schema(example = "2026-12-01T10:15:30") LocalDateTime timestamp,
        @Schema(example = "404") int status,
        @Schema(example = "Not Found") String erro,
        @Schema(example = "Projeto 99 não encontrado") String mensagem,
        @Schema(example = "/avaliador-de-projetos/projeto/99") String caminho,
        @Schema(description = "Erros por campo (só nos erros de validação)") List<CampoInvalido> campos
) {
    public DadosErro(HttpStatus status, String mensagem, String caminho) {
        this(LocalDateTime.now(), status.value(), status.getReasonPhrase(), mensagem, caminho, null);
    }

    public DadosErro(HttpStatus status, String mensagem, String caminho, List<CampoInvalido> campos) {
        this(LocalDateTime.now(), status.value(), status.getReasonPhrase(), mensagem, caminho, campos);
    }

    @Schema(description = "Campo com valor inválido")
    public record CampoInvalido(
            @Schema(example = "semestre") String campo,
            @Schema(example = "Semestre deve ser 1 ou 2") String mensagem) {
    }
}
