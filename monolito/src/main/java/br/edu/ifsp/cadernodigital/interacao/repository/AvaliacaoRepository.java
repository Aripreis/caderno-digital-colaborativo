package br.edu.ifsp.cadernodigital.interacao.repository;

import br.edu.ifsp.cadernodigital.interacao.entity.AvaliacaoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AvaliacaoRepository extends JpaRepository<AvaliacaoJpaEntity, UUID> {

    boolean existsByPublicacaoIdAndAvaliadorId(UUID publicacaoId, UUID avaliadorId);

    List<AvaliacaoJpaEntity> findByPublicacaoIdOrderByCriadoEmDesc(UUID publicacaoId);
}
