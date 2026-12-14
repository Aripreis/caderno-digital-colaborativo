package br.edu.ifsp.cadernodigital.shared.exception;

/**
 * Exceção base (Java puro, sem Spring) para erros de negócio de qualquer módulo.
 *
 * <p>Permite que o {@code GlobalExceptionHandler} trate erros de todos os módulos
 * sem precisar importar classes internas de nenhum deles (o shared não conhece os módulos).</p>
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
