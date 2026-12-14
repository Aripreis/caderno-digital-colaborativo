package br.edu.ifsp.cadernodigital.publicacao.application.usecase;

import br.edu.ifsp.cadernodigital.publicacao.application.command.RegistrarNotaProfessorCommand;
import br.edu.ifsp.cadernodigital.publicacao.domain.exception.PublicacaoNaoEncontradaException;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.Publicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.repository.PublicacaoRepository;

import java.time.Clock;
import java.time.LocalDateTime;

/** Caso de uso: inserir "Nota do Professor" e/ou revisar legenda (US-PRO-03). */
public class RegistrarNotaProfessorUseCase {

    private final PublicacaoRepository repository;
    private final Clock clock;

    public RegistrarNotaProfessorUseCase(PublicacaoRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public Publicacao executar(RegistrarNotaProfessorCommand comando) {
        Publicacao publicacao = repository.buscarPorId(comando.publicacaoId())
                .orElseThrow(() -> new PublicacaoNaoEncontradaException(comando.publicacaoId()));
        publicacao.registrarNotaProfessor(comando.professorId(), comando.notaProfessor(),
                comando.legenda(), LocalDateTime.now(clock));
        return repository.salvar(publicacao);
    }
}
