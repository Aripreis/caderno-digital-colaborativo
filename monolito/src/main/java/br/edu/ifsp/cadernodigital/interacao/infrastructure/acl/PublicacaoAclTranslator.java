package br.edu.ifsp.cadernodigital.interacao.infrastructure.acl;

import br.edu.ifsp.cadernodigital.interacao.exception.ServicoPublicacaoIndisponivelException;
import br.edu.ifsp.cadernodigital.interacao.port.PublicacaoInfo;
import org.springframework.stereotype.Component;

/**
 * Tradutor da Camada Anticorrupção (ACL): converte o contrato externo do
 * {@code publicacao-service} ({@link PublicacaoExternalResponse}) para o modelo
 * interno protegido do contexto {@code interacao} ({@link PublicacaoInfo}).
 */
@Component
public class PublicacaoAclTranslator {

    private static final String STATUS_EXTERNO_APROVADA = "APROVADA";

    public PublicacaoInfo traduzir(PublicacaoExternalResponse externo) {
        if (externo == null || externo.id() == null || externo.autorId() == null) {
            throw new ServicoPublicacaoIndisponivelException(
                    "Resposta inválida recebida do publicacao-service: contrato externo incompleto.");
        }
        boolean aprovada = STATUS_EXTERNO_APROVADA.equalsIgnoreCase(externo.status());
        return new PublicacaoInfo(externo.id(), externo.autorId(), aprovada);
    }
}
