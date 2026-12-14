package br.edu.ifsp.cadernodigital.publicacao.infrastructure.adapter;

import br.edu.ifsp.cadernodigital.publicacao.api.PublicacaoPort;
import br.edu.ifsp.cadernodigital.publicacao.api.PublicacaoResumoDTO;
import br.edu.ifsp.cadernodigital.publicacao.application.usecase.ConsultarPublicacaoUseCase;
import br.edu.ifsp.cadernodigital.publicacao.infrastructure.web.PublicacaoWebMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Implementação LOCAL (in-process) da API pública {@link PublicacaoPort}.
 *
 * <p>Ativa quando {@code cadernodigital.publicacao.integracao=local} (padrão). Na Fase 5, esta classe
 * sai do monólito junto com o módulo e é substituída por um {@code PublicacaoPortHttpAdapter}
 * (RestClient/OpenFeign) que chama {@code GET /api/publicacoes/{id}/resumo} no microsserviço.</p>
 */
@Component
@ConditionalOnProperty(name = "cadernodigital.publicacao.integracao", havingValue = "local", matchIfMissing = true)
public class PublicacaoPortLocalAdapter implements PublicacaoPort {

    private final ConsultarPublicacaoUseCase consultarPublicacao;

    public PublicacaoPortLocalAdapter(ConsultarPublicacaoUseCase consultarPublicacao) {
        this.consultarPublicacao = consultarPublicacao;
    }

    @Override
    public Optional<PublicacaoResumoDTO> buscarResumoPorId(UUID publicacaoId) {
        return consultarPublicacao.buscar(publicacaoId).map(PublicacaoWebMapper::paraResumo);
    }
}
