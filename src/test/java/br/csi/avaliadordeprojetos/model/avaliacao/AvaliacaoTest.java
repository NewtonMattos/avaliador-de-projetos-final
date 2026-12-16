package br.csi.avaliadordeprojetos.model.avaliacao;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Testes unitários da regra de cálculo da nota final (não precisam de banco)
class AvaliacaoTest {

    @Test
    void notaFinalEhAMediaDosQuatroCriterios() {
        BigDecimal notaFinal = Avaliacao.calcularNotaFinal(
                new BigDecimal("9"), new BigDecimal("8.5"), new BigDecimal("9.5"), new BigDecimal("8"));
        assertEquals(new BigDecimal("8.75"), notaFinal);
    }

    @Test
    void notaFinalArredondaParaDuasCasas() {
        // 25.5 / 4 = 6.375 -> 6.38
        BigDecimal notaFinal = Avaliacao.calcularNotaFinal(
                new BigDecimal("6"), new BigDecimal("7"), new BigDecimal("6.5"), new BigDecimal("6"));
        assertEquals(new BigDecimal("6.38"), notaFinal);
    }

    @Test
    void situacaoDoProjetoPelaMedia() {
        assertEquals(DadosResultadoProjeto.Situacao.APROVADO, DadosResultadoProjeto.situacaoPara(new BigDecimal("7.00")));
        assertEquals(DadosResultadoProjeto.Situacao.REPROVADO, DadosResultadoProjeto.situacaoPara(new BigDecimal("6.99")));
        assertEquals(DadosResultadoProjeto.Situacao.SEM_AVALIACAO, DadosResultadoProjeto.situacaoPara(null));
    }
}
