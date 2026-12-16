package br.csi.avaliadordeprojetos.model.usuario;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// DTO de entrada para cadastrar um usuário
@Schema(description = "Dados para cadastrar um usuário")
public record DadosCadastroUsuario(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 100)
        @Schema(example = "Prof. Alencar")
        String nome,

        @NotBlank(message = "Login é obrigatório")
        @Email(message = "Login deve ser um e-mail válido")
        @Size(max = 100)
        @Schema(example = "alencar@ufsm.br")
        String login,

        @NotBlank(message = "Senha é obrigatória")
        @Size(min = 6, max = 50, message = "Senha deve ter entre 6 e 50 caracteres")
        @Schema(example = "senha123")
        String senha,

        @NotNull(message = "Permissão é obrigatória (ROLE_ADMIN, ROLE_PROFESSOR ou ROLE_ALUNO)")
        @Schema(example = "ROLE_PROFESSOR")
        Perfil permissao
) {
}
