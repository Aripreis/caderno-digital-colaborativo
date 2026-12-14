package br.edu.ifsp.cadernodigital.interacao.port;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta de saída (Gateway) pertencente ao contexto {@code interacao}.
 *
 * <p>Na Fase 4 era atendida em memória dentro do mesmo processo; na Fase 5 é
 * implementada por {@code PublicacaoHttpAdapter} usando {@code RestClient} + ACL,
 * mantendo {@code InteracaoService} completamente inalterado nas suas regras de negócio.</p>
 */
public interface PublicacaoPort {

    Optional<PublicacaoInfo> buscarResumoPorId(UUID publicacaoId);
}
