package br.csi.avaliadordeprojetos.model.usuario;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity(name = "Usuario")
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    private String login;

    // sempre criptografada com BCrypt (nunca sai nas respostas)
    private String senha;

    // gravado como texto: ROLE_ADMIN, ROLE_PROFESSOR ou ROLE_ALUNO
    @Enumerated(EnumType.STRING)
    private Perfil permissao;

    public Usuario(String nome, String login, String senhaCriptografada, Perfil permissao) {
        this.nome = nome;
        this.login = login;
        this.senha = senhaCriptografada;
        this.permissao = permissao;
    }
}
