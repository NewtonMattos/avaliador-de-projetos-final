package br.csi.avaliadordeprojetos.model.aluno;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// DTO do endereço (entrada e saída)
@Schema(description = "Endereço do aluno")
public record DadosEndereco(
        @Size(max = 100) @Schema(example = "Av. Roraima")
        String logradouro,

        @Size(max = 20) @Schema(example = "1000")
        String numero,

        @Size(max = 100) @Schema(example = "Prédio 07")
        String complemento,

        @Size(max = 100) @Schema(example = "Camobi")
        String bairro,

        @Pattern(regexp = "\\d{5}-?\\d{3}", message = "CEP deve ter o formato 00000-000")
        @Schema(example = "97105-900")
        String cep,

        @Size(max = 100) @Schema(example = "Santa Maria")
        String cidade,

        @Pattern(regexp = "[A-Za-z]{2}", message = "UF deve ter 2 letras")
        @Schema(example = "RS")
        String uf
) {
    public DadosEndereco(Endereco e) {
        this(e.getLogradouro(), e.getNumero(), e.getComplemento(), e.getBairro(),
                e.getCep(), e.getCidade(), e.getUf());
    }
}
