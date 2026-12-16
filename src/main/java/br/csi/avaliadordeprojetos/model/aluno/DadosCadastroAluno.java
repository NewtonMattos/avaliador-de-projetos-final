package br.csi.avaliadordeprojetos.model.aluno;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// DTO de entrada para cadastrar / atualizar um aluno
@Schema(description = "Dados para cadastrar ou atualizar um aluno")
public record DadosCadastroAluno(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
        @Schema(example = "Pietra Souza")
        String nome,

        @NotBlank(message = "Matrícula é obrigatória")
        @Pattern(regexp = "\\d{5,20}", message = "Matrícula deve ter apenas números (5 a 20 dígitos)")
        @Schema(example = "2026010")
        String matricula,

        @NotBlank(message = "E-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Size(max = 100)
        @Schema(example = "pietra.souza@ufsm.br")
        String email,

        @Valid
        DadosEndereco endereco
) {
}
