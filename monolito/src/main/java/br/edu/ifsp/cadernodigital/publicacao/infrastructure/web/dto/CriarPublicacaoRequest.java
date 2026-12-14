package br.edu.ifsp.cadernodigital.publicacao.infrastructure.web.dto;

import br.edu.ifsp.cadernodigital.publicacao.domain.model.TipoMidia;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Corpo de {@code POST /api/publicacoes}.
 * Bean Validation cobre campos obrigatórios (400); regras de negócio (4:5, 60s, 50 MB) ficam no domínio (422).
 */
public record CriarPublicacaoRequest(
        @NotNull UUID autorId,
        @NotNull UUID disciplinaId,
        @NotNull UUID professorId,
        @NotNull UUID turmaId,
        @NotNull @PastOrPresent @Schema(example = "2026-12-10") LocalDate dataAula,
        @NotNull @Schema(type = "string", example = "19:00") LocalTime horarioAula,
        @NotNull TipoMidia tipoMidia,
        @NotBlank @Schema(example = "4:5") String proporcao,
        @NotNull @Positive @Schema(example = "3.2") Double tamanhoMb,
        @Schema(description = "Obrigatório para VIDEO (máx. 60s)", example = "45") Integer duracaoSegundos,
        @NotBlank @Size(max = 2200) String legenda,
        @NotBlank @Size(max = 500) String textoAlternativo,
        @Size(max = 500) String urlMidia,
        @Schema(description = "Política docente: false = professor proíbe fotos/vídeos (HTTP 403). Padrão: true")
        Boolean permitidaPeloProfessor,
        @Schema(description = "Política docente: vídeos exigem aprovação prévia. Padrão: false")
        Boolean exigeAprovacaoPrevia
) {
}
