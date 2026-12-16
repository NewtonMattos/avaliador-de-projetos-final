package br.csi.avaliadordeprojetos.model.usuario;

import io.swagger.v3.oas.annotations.media.Schema;

// DTO de saída: devolve o usuário SEM a senha
@Schema(description = "Usuário (sem a senha)")
public record DadosUsuario(
        @Schema(example = "2") Long id,
        @Schema(example = "Prof. Avaliador") String nome,
        @Schema(example = "professor@teste") String login,
        @Schema(example = "ROLE_PROFESSOR") Perfil permissao
) {
    public DadosUsuario(Usuario u) {
        this(u.getId(), u.getNome(), u.getLogin(), u.getPermissao());
    }
}
