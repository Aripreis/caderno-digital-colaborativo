package br.edu.ifsp.cadernodigital.publicacao.api;

import java.util.Optional;
import java.util.UUID;

/**
 * API PÚBLICA do módulo Publicação (porta/fachada).
 *
 * <p>É o ÚNICO ponto pelo qual outros módulos (ex.: interacao) podem consultar o acervo.
 * Na Fase 4 a implementação é local ({@code PublicacaoPortLocalAdapter}); na Fase 5 ela será
 * substituída por um cliente HTTP para o microsserviço, sem alterar quem consome esta interface.</p>
 */
public interface PublicacaoPort {

    /**
     * Busca o resumo de uma publicação, independentemente do status.
     *
     * @return resumo da publicação ou {@link Optional#empty()} se ela não existir
     */
    Optional<PublicacaoResumoDTO> buscarResumoPorId(UUID publicacaoId);
}
