package br.edu.ifsp.cadernodigital.moderacao.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record DenunciaCriticaDTO(
        UUID denunciaId,
        UUID publicacaoId,
        String motivoPrincipal,
        int totalSinalizacoes,
        String nivelSeveridade,
        String statusModeracao,
        LocalDateTime primeiraSinalizacaoEm
) {
}
