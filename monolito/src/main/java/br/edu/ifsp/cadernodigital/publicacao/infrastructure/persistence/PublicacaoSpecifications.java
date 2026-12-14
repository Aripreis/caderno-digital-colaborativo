package br.edu.ifsp.cadernodigital.publicacao.infrastructure.persistence;

import br.edu.ifsp.cadernodigital.publicacao.domain.model.FiltroPublicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.StatusPublicacao;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Traduz o {@link FiltroPublicacao} do domínio em critérios JPA combináveis. */
final class PublicacaoSpecifications {

    private PublicacaoSpecifications() {
    }

    static Specification<PublicacaoJpaEntity> aprovadasCom(FiltroPublicacao filtro) {
        return (root, query, cb) -> {
            List<Predicate> predicados = new ArrayList<>();
            predicados.add(cb.equal(root.get("status"), StatusPublicacao.APROVADA));

            if (filtro.disciplinaId() != null) {
                predicados.add(cb.equal(root.get("disciplinaId"), filtro.disciplinaId()));
            }
            if (filtro.professorId() != null) {
                predicados.add(cb.equal(root.get("professorId"), filtro.professorId()));
            }
            if (filtro.turmaId() != null) {
                predicados.add(cb.equal(root.get("turmaId"), filtro.turmaId()));
            }
            if (filtro.dataAula() != null) {
                predicados.add(cb.equal(root.get("dataAula"), filtro.dataAula()));
            }
            if (filtro.palavraChave() != null) {
                String like = "%" + filtro.palavraChave().toLowerCase(Locale.ROOT) + "%";
                predicados.add(cb.or(
                        cb.like(cb.lower(root.<String>get("legenda")), like),
                        cb.like(cb.lower(root.<String>get("textoAlternativo")), like),
                        cb.like(cb.lower(root.<String>get("notaProfessor")), like)));
            }
            return cb.and(predicados.toArray(Predicate[]::new));
        };
    }
}
