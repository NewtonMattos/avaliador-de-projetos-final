package br.csi.avaliadordeprojetos.infra.exception;

// Usuário autenticado sem direito sobre o recurso (ex.: editar avaliação de outro) -> 403 Forbidden
public class AcessoNegadoException extends RuntimeException {

    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
