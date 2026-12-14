package br.edu.ifsp.cadernodigital.publicacao.domain.model;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Critérios opcionais e combináveis para busca no acervo. Campos nulos são ignorados.
 */
public record FiltroPublicacao(
        UUID disciplinaId,
        UUID professorId,
        UUID turmaId,
        LocalDate dataAula,
        String palavraChave
) {

    public FiltroPublicacao {
        palavraChave = (palavraChave == null || palavraChave.isBlank()) ? null : palavraChave.trim();
    }

    public static FiltroPublicacao vazio() {
        return new FiltroPublicacao(null, null, null, null, null);
    }
}
