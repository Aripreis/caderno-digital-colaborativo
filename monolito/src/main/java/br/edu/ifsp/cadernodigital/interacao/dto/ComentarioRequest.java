package br.edu.ifsp.cadernodigital.interacao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Corpo de {@code POST /api/interacoes/publicacoes/{publicacaoId}/comentarios}.
 * Comentários são estritamente públicos e vinculados à publicação (HS11 — sem chat privado).
 */
public record ComentarioRequest(
        @NotNull
        @Schema(description = "ID do autor do comentário")
        UUID autorId,
        @NotBlank
        @Size(max = 2000)
        @Schema(description = "Texto público do comentário ou resposta à dúvida", example = "Alguém sabe por que usamos ACL entre o monólito e o SUAP?")
        String conteudo,
        @Schema(description = "Opcional: ID do comentário pai para resposta encadeada na mesma publicação")
        UUID comentarioPaiId
) {
}
