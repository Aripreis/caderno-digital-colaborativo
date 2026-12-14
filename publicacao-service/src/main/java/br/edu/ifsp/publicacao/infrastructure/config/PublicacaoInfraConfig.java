package br.edu.ifsp.publicacao.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class PublicacaoInfraConfig {

    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("America/Sao_Paulo"));
    }

    @Bean
    public OpenAPI publicacaoServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Publicação e Acervo Pedagógico - Microsserviço (Fase 5)")
                .version("0.1.0")
                .description("""
                        Microsserviço independente extraído do Monólito Modular do Caderno Digital Colaborativo (IFSP).
                        Arquitetura interna: Clean Architecture (Domain puro -> Application Use Cases -> Infrastructure Adapters).
                        Banco de dados exclusivo (Database per Service): jdbc:h2:mem:publicacao_db (ou PostgreSQL via profile docker).""")
                .contact(new Contact().name("IFSP Câmpus Guarulhos - Engenharia de Software")));
    }
}
