package br.edu.ifsp.cadernodigital.interacao.port;

import java.util.UUID;

/**
 * Modelo interno do contexto {@code interacao} para representar apenas o que importa
 * de uma publicação ao avaliar ou comentar.
 *
 * <p>Isola o domínio do monólito contra mudanças de nomenclatura, enums ou campos
 * no contrato JSON externo do {@code publicacao-service} (Camada Anticorrupção).</p>
 */
public record PublicacaoInfo(
        UUID id,
        UUID autorId,
        boolean aprovada
) {

    public boolean estaAprovada() {
        return aprovada;
    }
}
