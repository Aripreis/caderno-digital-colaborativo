package br.edu.ifsp.publicacao.domain.exception;

/**
 * Categorias de erro de domínio (Java puro, sem Spring).
 * O mapeamento para HTTP ocorre exclusivamente na camada de infraestrutura (GlobalExceptionHandler).
 */
public enum TipoErro {
    REQUISICAO_INVALIDA(400),
    ACESSO_NEGADO(403),
    NAO_ENCONTRADO(404),
    CONFLITO(409),
    REGRA_DE_NEGOCIO(422);

    private final int status;

    TipoErro(int status) {
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
