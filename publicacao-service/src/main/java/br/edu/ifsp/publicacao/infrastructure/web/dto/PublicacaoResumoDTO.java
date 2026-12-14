package br.edu.ifsp.publicacao.infrastructure.web.dto;

import java.util.UUID;

/**
 * DTO de resumo publicado pelo endpoint {@code GET /api/publicacoes/{id}/resumo}.
 * Mantém o contrato REST idêntico ao da Fase 4.
 */
public record PublicacaoResumoDTO(
        UUID id,
        UUID autorId,
        UUID disciplinaId,
        UUID professorId,
        UUID turmaId,
        String tipoMidia,
        String status,
        String legenda
) {
}
