package br.edu.ifsp.cadernodigital.publicacao.application.command;

import java.util.UUID;

public record AnexarArquivoCommand(
        UUID publicacaoId,
        UUID autorId,
        String nomeArquivo,
        double tamanhoMb
) {
}
