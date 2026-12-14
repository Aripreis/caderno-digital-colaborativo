package br.edu.ifsp.publicacao.domain.exception;

/**
 * Exceção base do domínio do microsserviço de Publicação (Java puro, livre de frameworks).
 */
public abstract class NegocioException extends RuntimeException {

    private final TipoErro tipo;

    protected NegocioException(TipoErro tipo, String mensagem) {
        super(mensagem);
        this.tipo = tipo;
    }

    public TipoErro getTipo() {
        return tipo;
    }
}
