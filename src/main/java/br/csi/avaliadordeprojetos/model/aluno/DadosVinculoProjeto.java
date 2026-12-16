package br.csi.avaliadordeprojetos.model.aluno;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

// DTO de entrada para vincular um aluno a um projeto
@Schema(description = "Projeto ao qual o aluno será vinculado")
public record DadosVinculoProjeto(
        @NotNull(message = "projetoId é obrigatório")
        @Schema(example = "3")
        Long projetoId
) {
}
