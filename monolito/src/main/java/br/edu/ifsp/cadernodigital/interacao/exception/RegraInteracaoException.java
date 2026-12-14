package br.edu.ifsp.cadernodigital.interacao.exception;

import br.edu.ifsp.cadernodigital.shared.exception.NegocioException;
import br.edu.ifsp.cadernodigital.shared.exception.TipoErro;

/** Violação de regra de negócio do contexto de Interação (HTTP 422). */
public class RegraInteracaoException extends NegocioException {

    public RegraInteracaoException(String mensagem) {
        super(TipoErro.REGRA_DE_NEGOCIO, mensagem);
    }
}
