package br.edu.ifsp.cadernodigital.publicacao.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/** Corpo de {@code POST /api/publicacoes/{id}/anexos}. Upload binário fora do escopo do MVP: registra metadados. */
public record AnexoRequest(
        @NotNull UUID autorId,
        @NotBlank @Size(max = 255) @Schema(example = "lista-exercicios.pdf") String nomeArquivo,
        @NotNull @Positive @Schema(example = "1.5") Double tamanhoMb
) {
}
