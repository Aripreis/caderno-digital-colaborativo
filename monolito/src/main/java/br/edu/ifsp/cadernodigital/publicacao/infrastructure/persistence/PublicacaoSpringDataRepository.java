package br.edu.ifsp.cadernodigital.publicacao.infrastructure.persistence;

import br.edu.ifsp.cadernodigital.publicacao.domain.model.StatusPublicacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

/** Repositório Spring Data — detalhe de infraestrutura, invisível para domínio e aplicação. */
public interface PublicacaoSpringDataRepository
        extends JpaRepository<PublicacaoJpaEntity, UUID>, JpaSpecificationExecutor<PublicacaoJpaEntity> {

    List<PublicacaoJpaEntity> findByStatusAndProfessorIdOrderByCriadoEmAsc(StatusPublicacao status, UUID professorId);
}
