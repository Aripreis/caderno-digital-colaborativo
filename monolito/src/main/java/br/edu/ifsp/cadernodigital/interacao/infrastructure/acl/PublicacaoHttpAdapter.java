package br.edu.ifsp.cadernodigital.interacao.infrastructure.acl;

import br.edu.ifsp.cadernodigital.interacao.exception.ServicoPublicacaoIndisponivelException;
import br.edu.ifsp.cadernodigital.interacao.port.PublicacaoInfo;
import br.edu.ifsp.cadernodigital.interacao.port.PublicacaoPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador HTTP (Spring {@link RestClient}) + Camada Anticorrupção (ACL) para o {@code publicacao-service}.
 *
 * <p>Tratamento explícito de falhas remotas:
 * <ul>
 *   <li>404 do microsserviço &rarr; {@link Optional#empty()} (vira HTTP 404 no monólito);</li>
 *   <li>{@link ResourceAccessException} (serviço desligado, conexão recusada ou timeout)
 *       ou erro 5xx &rarr; {@link ServicoPublicacaoIndisponivelException} (HTTP 503 Service Unavailable).</li>
 * </ul>
 */
@Component
public class PublicacaoHttpAdapter implements PublicacaoPort {

    private static final Logger log = LoggerFactory.getLogger(PublicacaoHttpAdapter.class);

    private final RestClient restClient;
    private final PublicacaoAclTranslator translator;
    private final String baseUrl;

    public PublicacaoHttpAdapter(RestClient publicacaoRestClient,
                                 PublicacaoAclTranslator translator,
                                 @Value("${services.publicacao.url}") String baseUrl) {
        this.restClient = publicacaoRestClient;
        this.translator = translator;
        this.baseUrl = baseUrl;
    }

    @Override
    public Optional<PublicacaoInfo> buscarResumoPorId(UUID publicacaoId) {
        long inicioNs = System.nanoTime();
        try {
            PublicacaoExternalResponse externo = restClient.get()
                    .uri("/api/publicacoes/{id}/resumo", publicacaoId)
                    .retrieve()
                    .body(PublicacaoExternalResponse.class);

            return Optional.of(translator.traduzir(externo));
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        } catch (ResourceAccessException ex) {
            long duracaoMs = (System.nanoTime() - inicioNs) / 1_000_000;
            log.warn("Falha de conexão com publicacao-service ({}) após {} ms: {}",
                    baseUrl, duracaoMs, ex.getMessage());
            throw new ServicoPublicacaoIndisponivelException(
                    "Serviço de Publicações (publicacao-service em " + baseUrl
                            + ") está indisponível ou não respondeu a tempo. Tente novamente mais tarde.");
        } catch (RestClientResponseException ex) {
            log.warn("Resposta inesperada HTTP {} do publicacao-service ({}): {}",
                    ex.getStatusCode().value(), baseUrl, ex.getMessage());
            throw new ServicoPublicacaoIndisponivelException(
                    "Falha na integração com o Serviço de Publicações (HTTP "
                            + ex.getStatusCode().value() + " retornado por " + baseUrl + ").");
        } catch (RestClientException ex) {
            log.warn("Erro ao comunicar com publicacao-service ({}): {}", baseUrl, ex.getMessage());
            throw new ServicoPublicacaoIndisponivelException(
                    "Erro de comunicação com o Serviço de Publicações em " + baseUrl + ".");
        }
    }
}
