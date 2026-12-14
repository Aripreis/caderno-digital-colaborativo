package br.edu.ifsp.cadernodigital.publicacao.application.command;

import java.util.UUID;

public record RegistrarNotaProfessorCommand(
        UUID publicacaoId,
        UUID professorId,
        String notaProfessor,
        String legenda
) {
}
