package br.edu.ifsp.publicacao.application.command;

import java.util.UUID;

public record RegistrarNotaProfessorCommand(
        UUID publicacaoId,
        UUID professorId,
        String notaProfessor,
        String legenda
) {
}
