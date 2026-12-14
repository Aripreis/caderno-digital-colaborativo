package br.edu.ifsp.cadernodigital.publicacao.infrastructure.persistence;

import br.edu.ifsp.cadernodigital.publicacao.domain.model.FiltroPublicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.Publicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.StatusPublicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.repository.PublicacaoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de saída: implementa a porta de domínio {@link PublicacaoRepository} usando Spring Data JPA.
 * Toda a conversão Domínio &lt;-&gt; JPA acontece aqui, dentro da transação.
 */
@Component
public class PublicacaoRepositoryJpaAdapter implements PublicacaoRepository {

    private final PublicacaoSpringDataRepository jpa;

    public PublicacaoRepositoryJpaAdapter(PublicacaoSpringDataRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    @Transactional
    public Publicacao salvar(Publicacao publicacao) {
        PublicacaoJpaEntity entidade = jpa.findById(publicacao.getId())
                .map(existente -> {
                    PublicacaoPersistenceMapper.atualizarEntidade(existente, publicacao);
                    return existente;
                })
                .orElseGet(() -> PublicacaoPersistenceMapper.paraNovaEntidade(publicacao));
        return PublicacaoPersistenceMapper.paraDominio(jpa.save(entidade));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Publicacao> buscarPorId(UUID id) {
        return jpa.findById(id).map(PublicacaoPersistenceMapper::paraDominio);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Publicacao> buscarAprovadas(FiltroPublicacao filtro) {
        return jpa.findAll(PublicacaoSpecifications.aprovadasCom(filtro), Sort.by(Sort.Direction.DESC, "criadoEm"))
                .stream()
                .map(PublicacaoPersistenceMapper::paraDominio)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Publicacao> buscarPendentesDoProfessor(UUID professorId) {
        return jpa.findByStatusAndProfessorIdOrderByCriadoEmAsc(StatusPublicacao.PENDENTE_APROVACAO, professorId)
                .stream()
                .map(PublicacaoPersistenceMapper::paraDominio)
                .toList();
    }
}
