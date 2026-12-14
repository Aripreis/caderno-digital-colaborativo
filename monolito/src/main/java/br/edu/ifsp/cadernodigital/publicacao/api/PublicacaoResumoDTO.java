package br.edu.ifsp.cadernodigital.publicacao.api;

import java.util.UUID;

/**
 * DTO de contrato publicado pelo módulo Publicação para os demais módulos.
 *
 * <p>Usa apenas tipos simples (UUID/String) — não expõe enums nem entidades do domínio —
 * para que o mesmo formato JSON sirva como contrato do endpoint
 * {@code GET /api/publicacoes/{id}/resumo} após a extração para microsserviço.</p>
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

    public static final String STATUS_APROVADA = "APROVADA";

    public boolean estaAprovada() {
        return STATUS_APROVADA.equals(status);
    }
}
