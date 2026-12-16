package br.csi.avaliadordeprojetos.model.projeto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// DTO de entrada para cadastrar / atualizar um projeto
@Schema(description = "Dados para cadastrar ou atualizar um projeto")
public record DadosCadastroProjeto(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
        @Schema(example = "Biblioteca Inteligente")
        String nome,

        @NotBlank(message = "Descrição é obrigatória")
        @Size(max = 1000, message = "Descrição deve ter no máximo 1000 caracteres")
        @Schema(example = "Sistema de empréstimo de livros com reserva pelo celular")
        String descricao,

        @NotNull(message = "Ano é obrigatório")
        @Min(value = 2000, message = "Ano deve estar entre 2000 e 2100")
        @Max(value = 2100, message = "Ano deve estar entre 2000 e 2100")
        @Schema(example = "2026")
        Integer ano,

        @NotNull(message = "Semestre é obrigatório")
        @Min(value = 1, message = "Semestre deve ser 1 ou 2")
        @Max(value = 2, message = "Semestre deve ser 1 ou 2")
        @Schema(example = "2")
        Integer semestre
) {
}
