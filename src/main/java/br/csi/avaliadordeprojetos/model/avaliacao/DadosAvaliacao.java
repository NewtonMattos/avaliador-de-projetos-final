package br.csi.avaliadordeprojetos.model.avaliacao;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

// DTO de saída de uma avaliação
@Schema(description = "Avaliação de um projeto")
public record DadosAvaliacao(
        @Schema(example = "1") Long id,
        UUID uuid,
        @Schema(example = "1") Long projetoId,
        @Schema(example = "Casa da Colina") String projetoNome,
        @Schema(example = "2") Long avaliadorId,
        @Schema(example = "Prof. Avaliador") String avaliadorNome,
        @Schema(example = "9.00") BigDecimal notaInovacao,
        @Schema(example = "8.50") BigDecimal notaFuncionalidade,
        @Schema(example = "9.50") BigDecimal notaApresentacao,
        @Schema(example = "8.00") BigDecimal notaDocumentacao,
        @Schema(description = "Média dos quatro critérios", example = "8.75") BigDecimal notaFinal,
        String comentario,
        LocalDateTime dataAvaliacao
) {
    public DadosAvaliacao(Avaliacao a) {
        this(a.getId(), a.getUuid(),
                a.getProjeto().getId(), a.getProjeto().getNome(),
                a.getAvaliador().getId(), a.getAvaliador().getNome(),
                a.getNotaInovacao(), a.getNotaFuncionalidade(), a.getNotaApresentacao(),
                a.getNotaDocumentacao(), a.getNotaFinal(), a.getComentario(), a.getDataAvaliacao());
    }
}
