package br.edu.ifsp.cadernodigital.interacao.infrastructure.acl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Configura o {@link RestClient} dedicado à comunicação síncrona com o {@code publicacao-service},
 * definindo URL parametrizada e timeouts explícitos de conexão e leitura.
 */
@Configuration
public class PublicacaoClientConfig {

    @Bean
    public RestClient publicacaoRestClient(
            RestClient.Builder builder,
            @Value("${services.publicacao.url}") String baseUrl,
            @Value("${services.publicacao.connect-timeout-ms:2000}") int connectTimeoutMs,
            @Value("${services.publicacao.read-timeout-ms:3000}") int readTimeoutMs) {

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        return builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}
