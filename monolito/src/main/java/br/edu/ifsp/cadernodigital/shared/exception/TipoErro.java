package br.edu.ifsp.cadernodigital.shared.exception;

/**
 * Categorias de erro de negócio, independentes de framework.
 * O mapeamento para HTTP fica no {@code GlobalExceptionHandler}.
 */
public enum TipoErro {
    REQUISICAO_INVALIDA(400),
    ACESSO_NEGADO(403),
    NAO_ENCONTRADO(404),
    CONFLITO(409),
    REGRA_DE_NEGOCIO(422),
    SERVICO_INDISPONIVEL(503);

    private final int status;

    TipoErro(int status) {
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
