package br.csi.avaliadordeprojetos.model.avaliacao;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

// DTO de saída: resultado consolidado de um projeto (usado no resultado e no ranking)
@Schema(description = "Resultado consolidado de um projeto")
public record DadosResultadoProjeto(
        @Schema(example = "1") Integer posicao,
        @Schema(example = "1") Long projetoId,
        @Schema(example = "Casa da Colina") String projetoNome,
        @Schema(example = "2026") Integer ano,
        @Schema(example = "2") Integer semestre,
        @Schema(example = "2") long quantidadeAvaliacoes,
        @Schema(description = "Média das notas finais", example = "8.63") BigDecimal media,
        @Schema(description = "APROVADO (média >= 7), REPROVADO ou SEM_AVALIACAO", example = "APROVADO")
        Situacao situacao
) {
    public static final BigDecimal MEDIA_APROVACAO = new BigDecimal("7.00");

    public enum Situacao { APROVADO, REPROVADO, SEM_AVALIACAO }

    public static Situacao situacaoPara(BigDecimal media) {
        if (media == null) {
            return Situacao.SEM_AVALIACAO;
        }
        return media.compareTo(MEDIA_APROVACAO) >= 0 ? Situacao.APROVADO : Situacao.REPROVADO;
    }
}
