package br.csi.avaliadordeprojetos.model.projeto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

// DTO de saída resumido (usado nas listagens)
@Schema(description = "Projeto (resumo)")
public record DadosProjeto(
        @Schema(example = "1") Long id,
        UUID uuid,
        @Schema(example = "Casa da Colina") String nome,
        @Schema(example = "Sistema de reservas para a pousada Casa da Colina") String descricao,
        @Schema(example = "2026") Integer ano,
        @Schema(example = "2") Integer semestre
) {
    public DadosProjeto(Projeto p) {
        this(p.getId(), p.getUuid(), p.getNome(), p.getDescricao(), p.getAno(), p.getSemestre());
    }
}
