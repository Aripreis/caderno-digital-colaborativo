package br.edu.ifsp.cadernodigital.publicacao.infrastructure.config;

import br.edu.ifsp.cadernodigital.publicacao.application.usecase.AnexarArquivoUseCase;
import br.edu.ifsp.cadernodigital.publicacao.application.usecase.BuscarPublicacoesUseCase;
import br.edu.ifsp.cadernodigital.publicacao.application.usecase.ConsultarPublicacaoUseCase;
import br.edu.ifsp.cadernodigital.publicacao.application.usecase.CriarPublicacaoUseCase;
import br.edu.ifsp.cadernodigital.publicacao.application.usecase.DecidirAprovacaoUseCase;
import br.edu.ifsp.cadernodigital.publicacao.application.usecase.RegistrarNotaProfessorUseCase;
import br.edu.ifsp.cadernodigital.publicacao.domain.repository.PublicacaoRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Composition root do módulo: os casos de uso são Java puro (sem @Service) e
 * são registrados como beans aqui, na camada mais externa.
 */
@Configuration
public class PublicacaoUseCaseConfig {

    @Bean
    CriarPublicacaoUseCase criarPublicacaoUseCase(PublicacaoRepository repository, Clock clock) {
        return new CriarPublicacaoUseCase(repository, clock);
    }

    @Bean
    AnexarArquivoUseCase anexarArquivoUseCase(PublicacaoRepository repository, Clock clock) {
        return new AnexarArquivoUseCase(repository, clock);
    }

    @Bean
    DecidirAprovacaoUseCase decidirAprovacaoUseCase(PublicacaoRepository repository) {
        return new DecidirAprovacaoUseCase(repository);
    }

    @Bean
    RegistrarNotaProfessorUseCase registrarNotaProfessorUseCase(PublicacaoRepository repository, Clock clock) {
        return new RegistrarNotaProfessorUseCase(repository, clock);
    }

    @Bean
    BuscarPublicacoesUseCase buscarPublicacoesUseCase(PublicacaoRepository repository) {
        return new BuscarPublicacoesUseCase(repository);
    }

    @Bean
    ConsultarPublicacaoUseCase consultarPublicacaoUseCase(PublicacaoRepository repository) {
        return new ConsultarPublicacaoUseCase(repository);
    }
}
