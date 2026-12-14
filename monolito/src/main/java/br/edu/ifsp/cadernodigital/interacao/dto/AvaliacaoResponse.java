package br.edu.ifsp.cadernodigital.interacao.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record AvaliacaoResponse(
        UUID id,
        UUID publicacaoId,
        UUID avaliadorId,
        int estrelas,
        String observacao,
        LocalDateTime criadoEm
) {
}
