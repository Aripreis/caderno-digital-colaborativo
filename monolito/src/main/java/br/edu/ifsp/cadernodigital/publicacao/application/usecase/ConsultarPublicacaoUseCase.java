package br.edu.ifsp.cadernodigital.publicacao.application.usecase;

import br.edu.ifsp.cadernodigital.publicacao.domain.exception.PublicacaoNaoEncontradaException;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.Publicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.repository.PublicacaoRepository;

import java.util.Optional;
import java.util.UUID;

/** Caso de uso: consultar uma publicação (detalhes ou resumo) por ID. */
public class ConsultarPublicacaoUseCase {

    private final PublicacaoRepository repository;

    public ConsultarPublicacaoUseCase(PublicacaoRepository repository) {
        this.repository = repository;
    }

    /** @throws PublicacaoNaoEncontradaException se não existir (HTTP 404) */
    public Publicacao executar(UUID id) {
        return buscar(id).orElseThrow(() -> new PublicacaoNaoEncontradaException(id));
    }

    public Optional<Publicacao> buscar(UUID id) {
        return id == null ? Optional.empty() : repository.buscarPorId(id);
    }
}
