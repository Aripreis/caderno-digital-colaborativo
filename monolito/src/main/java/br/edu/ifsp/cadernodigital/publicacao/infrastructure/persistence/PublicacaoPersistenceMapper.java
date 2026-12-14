package br.edu.ifsp.cadernodigital.publicacao.infrastructure.persistence;

import br.edu.ifsp.cadernodigital.publicacao.domain.model.Anexo;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.DadosPublicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.Publicacao;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Mapper Domínio &lt;-&gt; JPA. Mantém as entidades de domínio livres de anotações de persistência.
 */
final class PublicacaoPersistenceMapper {

    private PublicacaoPersistenceMapper() {
    }

    static Publicacao paraDominio(PublicacaoJpaEntity e) {
        DadosPublicacao dados = new DadosPublicacao(
                e.getAutorId(), e.getDisciplinaId(), e.getProfessorId(), e.getTurmaId(),
                e.getDataAula(), e.getHorarioAula(), e.getTipoMidia(), e.getProporcao(),
                e.getTamanhoMb(), e.getDuracaoSegundos(), e.getLegenda(), e.getTextoAlternativo(),
                e.getUrlMidia());
        List<Anexo> anexos = e.getAnexos().stream()
                .map(a -> Anexo.restaurar(a.getId(), a.getAutorId(), a.getNomeArquivo(),
                        a.getExtensao(), a.getTamanhoMb(), a.getAnexadoEm()))
                .toList();
        return Publicacao.restaurar(e.getId(), dados, e.getStatus(), e.getJustificativaRecusa(),
                e.getNotaProfessor(), e.getDataRevisaoLegenda(), e.getCriadoEm(), anexos);
    }

    static PublicacaoJpaEntity paraNovaEntidade(Publicacao p) {
        PublicacaoJpaEntity e = new PublicacaoJpaEntity(p.getId());
        e.setAutorId(p.getAutorId());
        e.setDisciplinaId(p.getDisciplinaId());
        e.setProfessorId(p.getProfessorId());
        e.setTurmaId(p.getTurmaId());
        e.setDataAula(p.getDataAula());
        e.setHorarioAula(p.getHorarioAula());
        e.setTipoMidia(p.getTipoMidia());
        e.setProporcao(p.getProporcao());
        e.setTamanhoMb(p.getTamanhoMb());
        e.setDuracaoSegundos(p.getDuracaoSegundos());
        e.setTextoAlternativo(p.getTextoAlternativo());
        e.setUrlMidia(p.getUrlMidia());
        e.setCriadoEm(p.getCriadoEm());
        atualizarEntidade(e, p);
        return e;
    }

    /** Copia o estado mutável do agregado para uma entidade já gerenciada pelo JPA. */
    static void atualizarEntidade(PublicacaoJpaEntity e, Publicacao p) {
        e.setLegenda(p.getLegenda());
        e.setStatus(p.getStatus());
        e.setJustificativaRecusa(p.getJustificativaRecusa());
        e.setNotaProfessor(p.getNotaProfessor());
        e.setDataRevisaoLegenda(p.getDataRevisaoLegenda());

        Set<UUID> existentes = e.getAnexos().stream().map(AnexoJpaEntity::getId).collect(Collectors.toSet());
        p.getAnexos().stream()
                .filter(a -> !existentes.contains(a.getId()))
                .forEach(a -> e.adicionarAnexo(new AnexoJpaEntity(a.getId(), a.getAutorId(),
                        a.getNomeArquivo(), a.getExtensao(), a.getTamanhoMb(), a.getAnexadoEm())));
    }
}
