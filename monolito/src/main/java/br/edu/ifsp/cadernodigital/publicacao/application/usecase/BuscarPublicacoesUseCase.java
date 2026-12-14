package br.edu.ifsp.cadernodigital.publicacao.application.usecase;

import br.edu.ifsp.cadernodigital.publicacao.domain.model.FiltroPublicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.Publicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.repository.PublicacaoRepository;

import java.util.List;
import java.util.UUID;

/** Caso de uso: consultar o acervo com filtros combinados (US-ALU-03, HS10) e a fila de aprovação docente. */
public class BuscarPublicacoesUseCase {

    private final PublicacaoRepository repository;

    public BuscarPublicacoesUseCase(PublicacaoRepository repository) {
        this.repository = repository;
    }

    /** Apenas publicações APROVADAS são visíveis no acervo. */
    public List<Publicacao> buscarAprovadas(FiltroPublicacao filtro) {
        return repository.buscarAprovadas(filtro == null ? FiltroPublicacao.vazio() : filtro);
    }

    public List<Publicacao> listarPendentesDoProfessor(UUID professorId) {
        return repository.buscarPendentesDoProfessor(professorId);
    }
}
