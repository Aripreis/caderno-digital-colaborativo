package br.edu.ifsp.cadernodigital.publicacao.application.usecase;

import br.edu.ifsp.cadernodigital.publicacao.application.command.DecidirAprovacaoCommand;
import br.edu.ifsp.cadernodigital.publicacao.domain.exception.DadosPublicacaoInvalidosException;
import br.edu.ifsp.cadernodigital.publicacao.domain.exception.PublicacaoNaoEncontradaException;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.Publicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.repository.PublicacaoRepository;

/** Caso de uso: professor aprova ou recusa (com justificativa) um vídeo pendente (US-PRO-02). */
public class DecidirAprovacaoUseCase {

    private final PublicacaoRepository repository;

    public DecidirAprovacaoUseCase(PublicacaoRepository repository) {
        this.repository = repository;
    }

    public Publicacao executar(DecidirAprovacaoCommand comando) {
        if (comando.decisao() == null) {
            throw new DadosPublicacaoInvalidosException("Campo obrigatório ausente: decisao (APROVAR ou RECUSAR).");
        }
        Publicacao publicacao = repository.buscarPorId(comando.publicacaoId())
                .orElseThrow(() -> new PublicacaoNaoEncontradaException(comando.publicacaoId()));

        switch (comando.decisao()) {
            case APROVAR -> publicacao.aprovar(comando.professorId());
            case RECUSAR -> publicacao.recusar(comando.professorId(), comando.justificativa());
        }
        return repository.salvar(publicacao);
    }
}
