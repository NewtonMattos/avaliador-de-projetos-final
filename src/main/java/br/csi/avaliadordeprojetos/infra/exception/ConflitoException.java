package br.csi.avaliadordeprojetos.infra.exception;

// Dado duplicado ou vínculo que impede a operação -> 409 Conflict
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
