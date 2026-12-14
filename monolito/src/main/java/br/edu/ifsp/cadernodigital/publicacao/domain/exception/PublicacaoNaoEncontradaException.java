package br.edu.ifsp.cadernodigital.publicacao.domain.exception;

import br.edu.ifsp.cadernodigital.shared.exception.NegocioException;
import br.edu.ifsp.cadernodigital.shared.exception.TipoErro;

import java.util.UUID;

public class PublicacaoNaoEncontradaException extends NegocioException {

    public PublicacaoNaoEncontradaException(UUID id) {
        super(TipoErro.NAO_ENCONTRADO, "Publicação não encontrada: " + id);
    }
}
