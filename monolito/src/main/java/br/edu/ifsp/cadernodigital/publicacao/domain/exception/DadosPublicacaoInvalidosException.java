package br.edu.ifsp.cadernodigital.publicacao.domain.exception;

import br.edu.ifsp.cadernodigital.shared.exception.NegocioException;
import br.edu.ifsp.cadernodigital.shared.exception.TipoErro;

/** Dados obrigatórios ausentes ou malformados (HTTP 400). */
public class DadosPublicacaoInvalidosException extends NegocioException {

    public DadosPublicacaoInvalidosException(String mensagem) {
        super(TipoErro.REQUISICAO_INVALIDA, mensagem);
    }
}
