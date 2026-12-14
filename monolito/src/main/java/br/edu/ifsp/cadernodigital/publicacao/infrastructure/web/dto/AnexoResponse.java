package br.edu.ifsp.cadernodigital.publicacao.infrastructure.web.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record AnexoResponse(
        UUID id,
        UUID autorId,
        String nomeArquivo,
        String extensao,
        double tamanhoMb,
        LocalDateTime anexadoEm
) {
}
