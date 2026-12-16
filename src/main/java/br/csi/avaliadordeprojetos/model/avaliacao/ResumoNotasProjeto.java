package br.csi.avaliadordeprojetos.model.avaliacao;

// Resultado bruto da consulta de ranking (count -> Long, avg -> Double)
public record ResumoNotasProjeto(
        Long projetoId,
        String projetoNome,
        Integer ano,
        Integer semestre,
        Long quantidade,
        Double media
) {
}
