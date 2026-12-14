package br.edu.ifsp.cadernodigital.publicacao.infrastructure.web;

import br.edu.ifsp.cadernodigital.publicacao.api.PublicacaoResumoDTO;
import br.edu.ifsp.cadernodigital.publicacao.application.command.CriarPublicacaoCommand;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.Anexo;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.DadosPublicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.Publicacao;
import br.edu.ifsp.cadernodigital.publicacao.infrastructure.web.dto.AnexoResponse;
import br.edu.ifsp.cadernodigital.publicacao.infrastructure.web.dto.CriarPublicacaoRequest;
import br.edu.ifsp.cadernodigital.publicacao.infrastructure.web.dto.PublicacaoResponse;

/**
 * Conversões DTO (web) &lt;-&gt; Command/Domínio. Também produz o {@link PublicacaoResumoDTO} de contrato,
 * usado tanto pelo endpoint /resumo quanto pelo adaptador local da {@code PublicacaoPort}.
 */
public final class PublicacaoWebMapper {

    private PublicacaoWebMapper() {
    }

    public static CriarPublicacaoCommand paraCommand(CriarPublicacaoRequest r) {
        DadosPublicacao dados = new DadosPublicacao(
                r.autorId(), r.disciplinaId(), r.professorId(), r.turmaId(),
                r.dataAula(), r.horarioAula(), r.tipoMidia(), r.proporcao(),
                r.tamanhoMb() == null ? 0 : r.tamanhoMb(), r.duracaoSegundos(),
                r.legenda(), r.textoAlternativo(), r.urlMidia());
        boolean permitida = r.permitidaPeloProfessor() == null || r.permitidaPeloProfessor();
        boolean exigeAprovacao = Boolean.TRUE.equals(r.exigeAprovacaoPrevia());
        return new CriarPublicacaoCommand(dados, permitida, exigeAprovacao);
    }

    public static PublicacaoResponse paraResponse(Publicacao p) {
        return new PublicacaoResponse(
                p.getId(), p.getAutorId(), p.getDisciplinaId(), p.getProfessorId(), p.getTurmaId(),
                p.getDataAula(), p.getHorarioAula(), p.getTipoMidia().name(), p.getProporcao(),
                p.getTamanhoMb(), p.getDuracaoSegundos(), p.getLegenda(), p.getTextoAlternativo(),
                p.getUrlMidia(), p.getStatus().name(), p.getJustificativaRecusa(), p.getNotaProfessor(),
                p.getDataRevisaoLegenda(), p.getCriadoEm(),
                p.getAnexos().stream().map(PublicacaoWebMapper::paraResponse).toList());
    }

    public static AnexoResponse paraResponse(Anexo a) {
        return new AnexoResponse(a.getId(), a.getAutorId(), a.getNomeArquivo(), a.getExtensao(),
                a.getTamanhoMb(), a.getAnexadoEm());
    }

    public static PublicacaoResumoDTO paraResumo(Publicacao p) {
        return new PublicacaoResumoDTO(p.getId(), p.getAutorId(), p.getDisciplinaId(), p.getProfessorId(),
                p.getTurmaId(), p.getTipoMidia().name(), p.getStatus().name(), p.getLegenda());
    }
}
