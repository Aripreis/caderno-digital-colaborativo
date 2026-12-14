package br.edu.ifsp.cadernodigital.interacao.exception;

import br.edu.ifsp.cadernodigital.shared.exception.NegocioException;
import br.edu.ifsp.cadernodigital.shared.exception.TipoErro;

/**
 * Lançada pela ACL quando o {@code publicacao-service} está fora do ar, sofre timeout
 * ou responde com erro 5xx (HTTP 503 Service Unavailable no monólito).
 */
public class ServicoPublicacaoIndisponivelException extends NegocioException {

    public ServicoPublicacaoIndisponivelException(String mensagem) {
        super(TipoErro.SERVICO_INDISPONIVEL, mensagem);
    }
}
