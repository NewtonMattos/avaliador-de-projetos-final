package br.csi.avaliadordeprojetos.model.usuario;

import io.swagger.v3.oas.annotations.media.Schema;

/*
    Perfis de acesso (authorities do Spring Security).
    O nome já começa com ROLE_, como nos slides da Aula 03.
*/
@Schema(description = "Perfil de acesso do usuário")
public enum Perfil {
    ROLE_ADMIN,      // tudo, inclusive gerenciar usuários
    ROLE_PROFESSOR,  // cadastra projetos/alunos e avalia projetos
    ROLE_ALUNO       // apenas consulta
}
