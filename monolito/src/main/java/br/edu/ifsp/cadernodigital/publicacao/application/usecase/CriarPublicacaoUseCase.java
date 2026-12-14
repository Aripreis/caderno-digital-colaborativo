package br.edu.ifsp.cadernodigital.publicacao.application.usecase;

import br.edu.ifsp.cadernodigital.publicacao.application.command.CriarPublicacaoCommand;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.Publicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.repository.PublicacaoRepository;

import java.time.Clock;
import java.time.LocalDateTime;

/** Caso de uso: publicar foto da lousa ou vídeo explicativo (US-ALU-01). Java puro, sem Spring. */
public class CriarPublicacaoUseCase {

    private final PublicacaoRepository repository;
    private final Clock clock;

    public CriarPublicacaoUseCase(PublicacaoRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public Publicacao executar(CriarPublicacaoCommand comando) {
        Publicacao publicacao = Publicacao.criar(
                comando.dados(),
                comando.permitidaPeloProfessor(),
                comando.exigeAprovacaoPrevia(),
                LocalDateTime.now(clock));
        return repository.salvar(publicacao);
    }
}
