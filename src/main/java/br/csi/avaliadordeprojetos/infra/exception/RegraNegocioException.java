package br.csi.avaliadordeprojetos.infra.exception;

// Requisição válida, mas que viola uma regra de negócio -> 422 Unprocessable Entity
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
