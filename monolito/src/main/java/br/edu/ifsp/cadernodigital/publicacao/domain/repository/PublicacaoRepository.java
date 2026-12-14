package br.edu.ifsp.cadernodigital.publicacao.domain.repository;

import br.edu.ifsp.cadernodigital.publicacao.domain.model.FiltroPublicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.Publicacao;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Porta de saída (Dependency Inversion): o domínio define o contrato e a
 * infraestrutura (JPA) fornece a implementação.
 */
public interface PublicacaoRepository {

    Publicacao salvar(Publicacao publicacao);

    Optional<Publicacao> buscarPorId(UUID id);

    /** Retorna SOMENTE publicações APROVADAS que atendem aos filtros combinados. */
    List<Publicacao> buscarAprovadas(FiltroPublicacao filtro);

    List<Publicacao> buscarPendentesDoProfessor(UUID professorId);
}
