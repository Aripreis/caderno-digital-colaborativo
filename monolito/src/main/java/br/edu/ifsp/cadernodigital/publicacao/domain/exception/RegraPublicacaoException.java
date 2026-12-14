package br.edu.ifsp.cadernodigital.publicacao.domain.exception;

import br.edu.ifsp.cadernodigital.shared.exception.NegocioException;
import br.edu.ifsp.cadernodigital.shared.exception.TipoErro;

/** Violação de regra de negócio do acervo (HTTP 422). */
public class RegraPublicacaoException extends NegocioException {

    public RegraPublicacaoException(String mensagem) {
        super(TipoErro.REGRA_DE_NEGOCIO, mensagem);
    }
}
