package br.edu.ifsp.cadernodigital.interacao.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ComentarioResponse(
        UUID id,
        UUID publicacaoId,
        UUID autorId,
        UUID comentarioPaiId,
        String conteudo,
        LocalDateTime criadoEm
) {
}
