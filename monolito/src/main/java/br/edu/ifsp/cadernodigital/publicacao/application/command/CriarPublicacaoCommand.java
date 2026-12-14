package br.edu.ifsp.cadernodigital.publicacao.application.command;

import br.edu.ifsp.cadernodigital.publicacao.domain.model.DadosPublicacao;

/**
 * Comando de entrada do caso de uso "Criar publicação".
 *
 * <p>{@code permitidaPeloProfessor} e {@code exigeAprovacaoPrevia} representam a política docente.
 * No MVP chegam na requisição; futuramente virão do contexto Privacidade.</p>
 */
public record CriarPublicacaoCommand(
        DadosPublicacao dados,
        boolean permitidaPeloProfessor,
        boolean exigeAprovacaoPrevia
) {
}
