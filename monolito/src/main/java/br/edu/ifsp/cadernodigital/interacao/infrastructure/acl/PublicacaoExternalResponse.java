package br.edu.ifsp.cadernodigital.interacao.infrastructure.acl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

/**
 * Representação do JSON bruto retornado por {@code GET /api/publicacoes/{id}/resumo}
 * (ou {@code GET /api/publicacoes/{id}}) do microsserviço {@code publicacao-service}.
 *
 * <p>Permanece restrito ao pacote {@code infrastructure.acl}: caso o microsserviço
 * renomeie campos no futuro, apenas este DTO e o {@link PublicacaoAclTranslator} mudam.</p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PublicacaoExternalResponse(
        @JsonProperty("id") UUID id,
        @JsonProperty("autorId") UUID autorId,
        @JsonProperty("disciplinaId") UUID disciplinaId,
        @JsonProperty("professorId") UUID professorId,
        @JsonProperty("turmaId") UUID turmaId,
        @JsonProperty("tipoMidia") String tipoMidia,
        @JsonProperty("status") String status,
        @JsonProperty("legenda") String legenda
) {
}
