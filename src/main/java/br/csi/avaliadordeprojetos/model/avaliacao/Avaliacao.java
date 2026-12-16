package br.csi.avaliadordeprojetos.model.avaliacao;

import br.csi.avaliadordeprojetos.model.projeto.Projeto;
import br.csi.avaliadordeprojetos.model.usuario.Usuario;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity(name = "Avaliacao")
@Table(name = "avaliacoes")
@Getter
@Setter
@NoArgsConstructor
public class Avaliacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private UUID uuid;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projeto_id")
    private Projeto projeto;

    // quem avaliou (usuário logado no momento do POST)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "avaliador_id")
    private Usuario avaliador;

    private BigDecimal notaInovacao;
    private BigDecimal notaFuncionalidade;
    private BigDecimal notaApresentacao;
    private BigDecimal notaDocumentacao;

    // calculada pela API: média dos quatro critérios
    private BigDecimal notaFinal;

    private String comentario;

    private LocalDateTime dataAvaliacao;

    public Avaliacao(Projeto projeto, Usuario avaliador, DadosCadastroAvaliacao dados) {
        this.projeto = projeto;
        this.avaliador = avaliador;
        atualizarNotas(dados.notaInovacao(), dados.notaFuncionalidade(),
                dados.notaApresentacao(), dados.notaDocumentacao(), dados.comentario());
    }

    @PrePersist
    private void antesDeInserir() {
        if (this.uuid == null) {
            this.uuid = UUID.randomUUID();
        }
        if (this.dataAvaliacao == null) {
            this.dataAvaliacao = LocalDateTime.now();
        }
    }

    public void atualizarNotas(BigDecimal inovacao, BigDecimal funcionalidade,
                               BigDecimal apresentacao, BigDecimal documentacao, String comentario) {
        this.notaInovacao = inovacao;
        this.notaFuncionalidade = funcionalidade;
        this.notaApresentacao = apresentacao;
        this.notaDocumentacao = documentacao;
        this.comentario = comentario;
        this.notaFinal = calcularNotaFinal(inovacao, funcionalidade, apresentacao, documentacao);
    }

    /*
        Regra de negócio: nota final = média simples dos quatro critérios,
        arredondada para 2 casas (ex.: 6 + 7 + 6.5 + 6 = 25.5 / 4 = 6.375 -> 6.38)
    */
    public static BigDecimal calcularNotaFinal(BigDecimal... notas) {
        BigDecimal soma = BigDecimal.ZERO;
        for (BigDecimal nota : notas) {
            soma = soma.add(nota);
        }
        return soma.divide(BigDecimal.valueOf(notas.length), 2, RoundingMode.HALF_UP);
    }
}
