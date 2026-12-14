package br.edu.ifsp.publicacao.domain.exception;

import br.edu.ifsp.publicacao.domain.exception.NegocioException;
import br.edu.ifsp.publicacao.domain.exception.TipoErro;

/** Operação proibida pela política docente ou por falta de permissão (HTTP 403). */
public class PublicacaoProibidaException extends NegocioException {

    public PublicacaoProibidaException(String mensagem) {
        super(TipoErro.ACESSO_NEGADO, mensagem);
    }
}
