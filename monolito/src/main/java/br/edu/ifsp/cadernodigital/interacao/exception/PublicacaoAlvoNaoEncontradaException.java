package br.edu.ifsp.cadernodigital.interacao.exception;

import br.edu.ifsp.cadernodigital.shared.exception.NegocioException;
import br.edu.ifsp.cadernodigital.shared.exception.TipoErro;

import java.util.UUID;

/**
 * Exceção própria do módulo Interação (HTTP 404) quando a publicação referenciada não existe,
 * evitando qualquer importação de classes internas do módulo Publicação.
 */
public class PublicacaoAlvoNaoEncontradaException extends NegocioException {

    public PublicacaoAlvoNaoEncontradaException(UUID publicacaoId) {
        super(TipoErro.NAO_ENCONTRADO, "Publicação não encontrada: " + publicacaoId);
    }
}
