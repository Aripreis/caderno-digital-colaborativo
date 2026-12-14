package br.edu.ifsp.cadernodigital.publicacao.domain.exception;

import br.edu.ifsp.cadernodigital.shared.exception.NegocioException;
import br.edu.ifsp.cadernodigital.shared.exception.TipoErro;

/** Operação proibida pela política docente ou por falta de permissão (HTTP 403). */
public class PublicacaoProibidaException extends NegocioException {

    public PublicacaoProibidaException(String mensagem) {
        super(TipoErro.ACESSO_NEGADO, mensagem);
    }
}
