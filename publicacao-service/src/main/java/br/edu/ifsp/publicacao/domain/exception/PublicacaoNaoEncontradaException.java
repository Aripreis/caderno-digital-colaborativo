package br.edu.ifsp.publicacao.domain.exception;

import br.edu.ifsp.publicacao.domain.exception.NegocioException;
import br.edu.ifsp.publicacao.domain.exception.TipoErro;

import java.util.UUID;

public class PublicacaoNaoEncontradaException extends NegocioException {

    public PublicacaoNaoEncontradaException(UUID id) {
        super(TipoErro.NAO_ENCONTRADO, "Publicação não encontrada: " + id);
    }
}
