package br.csi.avaliadordeprojetos.model.aluno;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

// DTO de saída: o que a API devolve sobre um aluno
@Schema(description = "Aluno")
public record DadosAluno(
        @Schema(example = "1") Long id,
        UUID uuid,
        @Schema(example = "Pietra Souza") String nome,
        @Schema(example = "2026001") String matricula,
        @Schema(example = "pietra@ufsm.br") String email,
        DadosEndereco endereco,
        @Schema(description = "Id do projeto do aluno (null se não tiver)", example = "1") Long projetoId,
        @Schema(example = "Casa da Colina") String projetoNome
) {
    public DadosAluno(Aluno a) {
        this(a.getId(), a.getUuid(), a.getNome(), a.getMatricula(), a.getEmail(),
                a.getEndereco() == null ? null : new DadosEndereco(a.getEndereco()),
                a.getProjeto() == null ? null : a.getProjeto().getId(),
                a.getProjeto() == null ? null : a.getProjeto().getNome());
    }
}
