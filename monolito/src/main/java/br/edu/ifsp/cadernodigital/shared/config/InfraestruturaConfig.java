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

    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("America/Sao_Paulo"));
    }

    @Bean
    public OpenAPI cadernoDigitalOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Caderno Digital Colaborativo - Monólito Modular (Fase 5)")
                .version("0.2.0")
                .description("""
                        Monólito Modular após a extração do contexto de Publicações para o microsserviço publicacao-service (porta 8081).
                        O módulo interacao consome o microsserviço remoto via Spring RestClient + Camada Anticorrupção (ACL).
                        Módulos dummy: acesso, privacidade, moderacao, gamificacao.""")
                .contact(new Contact().name("IFSP Câmpus Guarulhos - Engenharia de Software")));
    }
}
