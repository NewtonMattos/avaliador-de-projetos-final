package br.csi.avaliadordeprojetos.model.aluno;

import br.csi.avaliadordeprojetos.model.projeto.Projeto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity(name = "Aluno")
@Table(name = "alunos")
@Getter
@Setter
@NoArgsConstructor
public class Aluno {

    // chave primária interna (sequencial)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // identificador público, para não expor o id sequencial
    @Column(nullable = false, unique = true, updatable = false)
    private UUID uuid;

    private String nome;
    private String matricula;
    private String email;

    @Embedded
    private Endereco endereco;

    // N alunos -> 1 projeto (coluna projeto_id, migration V2)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projeto_id")
    private Projeto projeto;

    public Aluno(DadosCadastroAluno dados) {
        this.nome = dados.nome();
        this.matricula = dados.matricula();
        this.email = dados.email().toLowerCase();
        this.endereco = dados.endereco() == null ? null : new Endereco(dados.endereco());
    }

    // gera o uuid antes do INSERT (o banco também tem um default)
    @PrePersist
    private void gerarUuid() {
        if (this.uuid == null) {
            this.uuid = UUID.randomUUID();
        }
    }

    /*
        A entidade está MANAGED dentro da transação:
        basta alterar os atributos que o Hibernate faz o UPDATE no commit.
    */
    public void atualizar(DadosCadastroAluno dados) {
        this.nome = dados.nome();
        this.matricula = dados.matricula();
        this.email = dados.email().toLowerCase();
        if (dados.endereco() == null) {
            this.endereco = null;
        } else if (this.endereco == null) {
            this.endereco = new Endereco(dados.endereco());
        } else {
            this.endereco.atualizar(dados.endereco());
        }
    }
}
