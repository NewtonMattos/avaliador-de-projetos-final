package br.csi.avaliadordeprojetos.model.usuario;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

// DTO de entrada para atualizar um usuário: só os campos enviados mudam
@Schema(description = "Campos que podem ser alterados (todos opcionais)")
public record DadosAtualizacaoUsuario(
        @Size(min = 1, max = 100)
        @Schema(example = "Prof. Alencar Machado")
        String nome,

        @Size(min = 6, max = 50, message = "Senha deve ter entre 6 e 50 caracteres")
        @Schema(example = "novaSenha123")
        String senha,

        @Schema(example = "ROLE_ADMIN")
        Perfil permissao
) {
}
