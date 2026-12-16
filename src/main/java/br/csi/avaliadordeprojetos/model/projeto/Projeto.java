package br.csi.avaliadordeprojetos.model.projeto;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity(name = "Projeto")
@Table(name = "projetos")
@Getter
@Setter
@NoArgsConstructor
public class Projeto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private UUID uuid;

    private String nome;
    private String descricao;
    private Integer ano;
    private Integer semestre;

    public Projeto(DadosCadastroProjeto dados) {
        atualizar(dados);
    }

    @PrePersist
    private void gerarUuid() {
        if (this.uuid == null) {
            this.uuid = UUID.randomUUID();
        }
    }

    // entidade MANAGED: alterar os atributos já gera o UPDATE no commit
    public void atualizar(DadosCadastroProjeto dados) {
        this.nome = dados.nome();
        this.descricao = dados.descricao();
        this.ano = dados.ano();
        this.semestre = dados.semestre();
    }
}
