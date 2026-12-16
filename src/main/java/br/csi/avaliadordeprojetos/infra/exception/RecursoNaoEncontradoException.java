package br.csi.avaliadordeprojetos.infra.exception;

// Recurso (aluno, projeto, usuário, avaliação) não existe -> 404 Not Found
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
