package br.edu.ifsp.cadernodigital.publicacao.infrastructure.web.dto;

import br.edu.ifsp.cadernodigital.publicacao.application.command.DecisaoAprovacao;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/** Corpo de {@code PATCH /api/publicacoes/{id}/aprovacao}. */
public record AprovacaoRequest(
        @NotNull @Schema(description = "Professor responsável pela aula") UUID professorId,
        @NotNull DecisaoAprovacao decisao,
        @Size(max = 1000) @Schema(description = "Obrigatória quando decisao = RECUSAR") String justificativa
) {
}
