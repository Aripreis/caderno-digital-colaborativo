package br.edu.ifsp.cadernodigital.interacao.repository;

import br.edu.ifsp.cadernodigital.interacao.entity.ComentarioJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ComentarioRepository extends JpaRepository<ComentarioJpaEntity, UUID> {

    List<ComentarioJpaEntity> findByPublicacaoIdOrderByCriadoEmAsc(UUID publicacaoId);

    Optional<ComentarioJpaEntity> findByIdAndPublicacaoId(UUID id, UUID publicacaoId);
}
