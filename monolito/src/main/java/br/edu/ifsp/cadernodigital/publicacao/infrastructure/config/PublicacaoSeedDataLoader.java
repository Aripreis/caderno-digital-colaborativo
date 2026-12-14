package br.edu.ifsp.cadernodigital.publicacao.infrastructure.config;

import br.edu.ifsp.cadernodigital.publicacao.domain.model.DadosPublicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.Publicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.StatusPublicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.TipoMidia;
import br.edu.ifsp.cadernodigital.publicacao.domain.repository.PublicacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/**
 * Carga inicial com IDs FIXOS para facilitar testes manuais (ver README):
 * uma publicação APROVADA (foto) e uma PENDENTE_APROVACAO (vídeo).
 */
@Component
@ConditionalOnProperty(name = "cadernodigital.seed.enabled", havingValue = "true", matchIfMissing = true)
public class PublicacaoSeedDataLoader implements ApplicationRunner {

    public static final UUID PUBLICACAO_APROVADA_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    public static final UUID PUBLICACAO_PENDENTE_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    public static final UUID ALUNO_AUTOR_ID = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001");
    public static final UUID PROFESSOR_ID = UUID.fromString("bbbbbbbb-0000-0000-0000-000000000001");
    public static final UUID DISCIPLINA_ID = UUID.fromString("cccccccc-0000-0000-0000-000000000001");
    public static final UUID TURMA_ID = UUID.fromString("dddddddd-0000-0000-0000-000000000001");

    private static final Logger log = LoggerFactory.getLogger(PublicacaoSeedDataLoader.class);

    private final PublicacaoRepository repository;
    private final Clock clock;

    public PublicacaoSeedDataLoader(PublicacaoRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        LocalDateTime agora = LocalDateTime.now(clock);
        LocalDate ontem = agora.toLocalDate().minusDays(1);

        if (repository.buscarPorId(PUBLICACAO_APROVADA_ID).isEmpty()) {
            repository.salvar(Publicacao.restaurar(PUBLICACAO_APROVADA_ID,
                    new DadosPublicacao(ALUNO_AUTOR_ID, DISCIPLINA_ID, PROFESSOR_ID, TURMA_ID,
                            ontem, LocalTime.of(19, 0), TipoMidia.FOTO, "4:5", 2.4, null,
                            "Lousa de Engenharia de Software: padrões DDD estratégico e Context Map",
                            "Foto de lousa com diagrama de contextos delimitados ligados por setas",
                            "https://storage.ifsp.local/midias/lousa-ddd.jpg"),
                    StatusPublicacao.APROVADA, null, null, null, agora.minusHours(20), List.of()));
        }
        if (repository.buscarPorId(PUBLICACAO_PENDENTE_ID).isEmpty()) {
            repository.salvar(Publicacao.restaurar(PUBLICACAO_PENDENTE_ID,
                    new DadosPublicacao(ALUNO_AUTOR_ID, DISCIPLINA_ID, PROFESSOR_ID, TURMA_ID,
                            ontem, LocalTime.of(20, 40), TipoMidia.VIDEO, "4:5", 18.7, 52,
                            "Vídeo: explicação do professor sobre Anticorruption Layer",
                            "Vídeo vertical do professor explicando a camada anticorrupção na lousa",
                            "https://storage.ifsp.local/midias/acl.mp4"),
                    StatusPublicacao.PENDENTE_APROVACAO, null, null, null, agora.minusHours(19), List.of()));
        }
        log.info("Seed do módulo publicacao carregado: APROVADA={} PENDENTE_APROVACAO={}",
                PUBLICACAO_APROVADA_ID, PUBLICACAO_PENDENTE_ID);
    }
}
