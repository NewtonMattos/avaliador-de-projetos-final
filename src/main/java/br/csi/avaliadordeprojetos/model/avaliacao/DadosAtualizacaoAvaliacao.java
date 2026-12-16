package br.csi.avaliadordeprojetos.model.avaliacao;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

// DTO de entrada para corrigir as notas de uma avaliação (o projeto não muda)
@Schema(description = "Novas notas (0 a 10) da avaliação")
public record DadosAtualizacaoAvaliacao(
        @NotNull @DecimalMin("0.0") @DecimalMax("10.0") @Digits(integer = 2, fraction = 2)
        @Schema(example = "9") BigDecimal notaInovacao,

        @NotNull @DecimalMin("0.0") @DecimalMax("10.0") @Digits(integer = 2, fraction = 2)
        @Schema(example = "9") BigDecimal notaFuncionalidade,

        @NotNull @DecimalMin("0.0") @DecimalMax("10.0") @Digits(integer = 2, fraction = 2)
        @Schema(example = "8") BigDecimal notaApresentacao,

        @NotNull @DecimalMin("0.0") @DecimalMax("10.0") @Digits(integer = 2, fraction = 2)
        @Schema(example = "8.5") BigDecimal notaDocumentacao,

        @Size(max = 1000)
        @Schema(example = "Notas revisadas após a reapresentação.") String comentario
) {
}
