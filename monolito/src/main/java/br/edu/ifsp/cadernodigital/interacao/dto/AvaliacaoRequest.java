package br.edu.ifsp.cadernodigital.interacao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Corpo de {@code POST /api/interacoes/publicacoes/{publicacaoId}/avaliacoes}.
 */
public record AvaliacaoRequest(
        @NotNull @Schema(description = "ID do usuário que está avaliando (não pode ser o autor da publicação)")
        UUID avaliadorId,
        @NotNull
        @Min(value = 1, message = "A avaliação deve ter no mínimo 1 estrela.")
        @Max(value = 5, message = "A avaliação deve ter no máximo 5 estrelas.")
        @Schema(description = "Nota de clareza/qualidade de 1 a 5 estrelas", example = "5")
        Integer estrelas,
        @Size(max = 500)
        @Schema(description = "Observação opcional sobre a legibilidade ou qualidade", example = "Letra muito legível e esquema completo!")
        String observacao
) {
}
