package br.edu.ifsp.cadernodigital.publicacao.infrastructure.web.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record PublicacaoResponse(
        UUID id,
        UUID autorId,
        UUID disciplinaId,
        UUID professorId,
        UUID turmaId,
        LocalDate dataAula,
        LocalTime horarioAula,
        String tipoMidia,
        String proporcao,
        double tamanhoMb,
        Integer duracaoSegundos,
        String legenda,
        String textoAlternativo,
        String urlMidia,
        String status,
        String justificativaRecusa,
        String notaProfessor,
        LocalDateTime dataRevisaoLegenda,
        LocalDateTime criadoEm,
        List<AnexoResponse> anexos
) {
}
