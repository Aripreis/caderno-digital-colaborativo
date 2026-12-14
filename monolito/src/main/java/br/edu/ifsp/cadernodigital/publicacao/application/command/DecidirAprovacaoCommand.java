package br.edu.ifsp.cadernodigital.publicacao.application.command;

import java.util.UUID;

public record DecidirAprovacaoCommand(
        UUID publicacaoId,
        UUID professorId,
        DecisaoAprovacao decisao,
        String justificativa
) {
}
