package br.edu.ifsp.cadernodigital.shared.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class InfraestruturaConfig {

    /** Relógio injetável: facilita testes de regras dependentes de data/hora. */
    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("America/Sao_Paulo"));
    }

    @Bean
    public OpenAPI cadernoDigitalOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Caderno Digital Colaborativo - Monólito Modular")
                .version("0.1.0")
                .description("""
                        Backend do Caderno Digital Colaborativo (IFSP) organizado como Monólito Modular.
                        Módulos implementados: Publicação e Acervo Pedagógico (publicacao) e Interação (interacao).
                        Módulos dummy: acesso, privacidade, moderacao, gamificacao.""")
                .contact(new Contact().name("IFSP Câmpus Guarulhos - Engenharia de Software")));
    }
}
