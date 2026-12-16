package br.csi.avaliadordeprojetos.model.projeto;

import br.csi.avaliadordeprojetos.model.aluno.Aluno;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

// DTO de saída completo: projeto + integrantes + resumo das notas
@Schema(description = "Projeto com integrantes e resumo das avaliações")
public record DadosDetalhamentoProjeto(
        @Schema(example = "1") Long id,
        UUID uuid,
        @Schema(example = "Casa da Colina") String nome,
        String descricao,
        @Schema(example = "2026") Integer ano,
        @Schema(example = "2") Integer semestre,
        List<Integrante> integrantes,
        @Schema(example = "2") long quantidadeAvaliacoes,
        @Schema(description = "Média das notas finais (null se ainda não foi avaliado)", example = "8.63")
        BigDecimal media
) {
    public DadosDetalhamentoProjeto(Projeto p, List<Aluno> alunos, long quantidadeAvaliacoes, BigDecimal media) {
        this(p.getId(), p.getUuid(), p.getNome(), p.getDescricao(), p.getAno(), p.getSemestre(),
                alunos.stream().map(Integrante::new).toList(), quantidadeAvaliacoes, media);
    }

    @Schema(description = "Aluno integrante do projeto")
    public record Integrante(Long id, String nome, String matricula) {
        public Integrante(Aluno a) {
            this(a.getId(), a.getNome(), a.getMatricula());
        }
    }
}
