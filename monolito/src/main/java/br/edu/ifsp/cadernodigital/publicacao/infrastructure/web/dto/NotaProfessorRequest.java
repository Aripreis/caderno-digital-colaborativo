package br.edu.ifsp.cadernodigital.publicacao.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/** Corpo de {@code PATCH /api/publicacoes/{id}/nota-professor}. Informe notaProfessor e/ou legenda. */
public record NotaProfessorRequest(
        @NotNull @Schema(description = "Professor responsável pela aula") UUID professorId,
        @Size(max = 1000) String notaProfessor,
        @Size(max = 2200) @Schema(description = "Nova legenda (registra dataRevisaoLegenda)") String legenda
) {
}
