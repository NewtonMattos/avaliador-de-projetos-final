package br.csi.avaliadordeprojetos.model.avaliacao;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

// DTO de entrada para registrar uma avaliação
@Schema(description = "Notas (0 a 10) dadas a um projeto. O avaliador é o usuário do token.")
public record DadosCadastroAvaliacao(
        @NotNull(message = "projetoId é obrigatório")
        @Schema(example = "3")
        Long projetoId,

        @NotNull(message = "Nota de inovação é obrigatória")
        @DecimalMin(value = "0.0", message = "Notas vão de 0 a 10")
        @DecimalMax(value = "10.0", message = "Notas vão de 0 a 10")
        @Digits(integer = 2, fraction = 2, message = "Use no máximo 2 casas decimais")
        @Schema(example = "8.5")
        BigDecimal notaInovacao,

        @NotNull(message = "Nota de funcionalidade é obrigatória")
        @DecimalMin(value = "0.0", message = "Notas vão de 0 a 10")
        @DecimalMax(value = "10.0", message = "Notas vão de 0 a 10")
        @Digits(integer = 2, fraction = 2, message = "Use no máximo 2 casas decimais")
        @Schema(example = "9")
        BigDecimal notaFuncionalidade,

        @NotNull(message = "Nota de apresentação é obrigatória")
        @DecimalMin(value = "0.0", message = "Notas vão de 0 a 10")
        @DecimalMax(value = "10.0", message = "Notas vão de 0 a 10")
        @Digits(integer = 2, fraction = 2, message = "Use no máximo 2 casas decimais")
        @Schema(example = "7.5")
        BigDecimal notaApresentacao,

        @NotNull(message = "Nota de documentação é obrigatória")
        @DecimalMin(value = "0.0", message = "Notas vão de 0 a 10")
        @DecimalMax(value = "10.0", message = "Notas vão de 0 a 10")
        @Digits(integer = 2, fraction = 2, message = "Use no máximo 2 casas decimais")
        @Schema(example = "8")
        BigDecimal notaDocumentacao,

        @Size(max = 1000, message = "Comentário deve ter no máximo 1000 caracteres")
        @Schema(example = "Projeto bem estruturado, faltou tratar erros no front.")
        String comentario
) {
}
