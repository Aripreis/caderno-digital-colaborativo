package br.edu.ifsp.cadernodigital.publicacao.domain.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Dados descritivos de uma publicação (mídia + vínculo com a aula).
 * Referências a outros contextos (autor, disciplina, professor, turma) são apenas IDs.
 */
public record DadosPublicacao(
        UUID autorId,
        UUID disciplinaId,
        UUID professorId,
        UUID turmaId,
        LocalDate dataAula,
        LocalTime horarioAula,
        TipoMidia tipoMidia,
        String proporcao,
        double tamanhoMb,
        Integer duracaoSegundos,
        String legenda,
        String textoAlternativo,
        String urlMidia
) {

    DadosPublicacao normalizados(Integer duracaoNormalizada) {
        return new DadosPublicacao(autorId, disciplinaId, professorId, turmaId, dataAula, horarioAula, tipoMidia,
                proporcao.trim(), tamanhoMb, duracaoNormalizada, legenda.trim(), textoAlternativo.trim(),
                urlMidia == null || urlMidia.isBlank() ? null : urlMidia.trim());
    }
}
