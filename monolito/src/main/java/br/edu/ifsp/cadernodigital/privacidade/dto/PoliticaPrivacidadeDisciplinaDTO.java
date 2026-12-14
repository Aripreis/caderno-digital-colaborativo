package br.edu.ifsp.cadernodigital.privacidade.dto;

import java.time.LocalDate;
import java.util.UUID;

public record PoliticaPrivacidadeDisciplinaDTO(
        UUID disciplinaId,
        UUID professorId,
        boolean permiteFotosLousa,
        boolean permiteVideosExplicativos,
        boolean exigeAprovacaoPreviaAudioVideo,
        String versaoTermoLgpdExigida,
        LocalDate atualizadoEm
) {
}
