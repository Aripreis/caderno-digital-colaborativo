package br.edu.ifsp.cadernodigital.interacao.service;

import br.edu.ifsp.cadernodigital.interacao.dto.AvaliacaoRequest;
import br.edu.ifsp.cadernodigital.interacao.dto.AvaliacaoResponse;
import br.edu.ifsp.cadernodigital.interacao.dto.ComentarioRequest;
import br.edu.ifsp.cadernodigital.interacao.dto.ComentarioResponse;
import br.edu.ifsp.cadernodigital.interacao.entity.AvaliacaoJpaEntity;
import br.edu.ifsp.cadernodigital.interacao.entity.ComentarioJpaEntity;
import br.edu.ifsp.cadernodigital.interacao.exception.PublicacaoAlvoNaoEncontradaException;
import br.edu.ifsp.cadernodigital.interacao.exception.RegraInteracaoException;
import br.edu.ifsp.cadernodigital.interacao.repository.AvaliacaoRepository;
import br.edu.ifsp.cadernodigital.interacao.repository.ComentarioRepository;
import br.edu.ifsp.cadernodigital.publicacao.api.PublicacaoPort;
import br.edu.ifsp.cadernodigital.publicacao.api.PublicacaoResumoDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Serviço de aplicação do módulo Interação e Avaliação Colaborativa.
 *
 * <p>RESPEITO ÀS FRONTEIRAS DE MÓDULO:
 * este serviço comunica-se com o contexto {@code publicacao} EXCLUSIVAMENTE pela porta pública
 * {@link PublicacaoPort} e pelo DTO público {@link PublicacaoResumoDTO}. Nunca importa
 * repositórios, entidades ou casos de uso internos de {@code publicacao}. Na Fase 5, quando
 * {@code PublicacaoPort} passar a ser implementada por um cliente HTTP, nenhuma linha desta
 * classe precisará mudar.</p>
 */
@Service
public class InteracaoService {

    private final PublicacaoPort publicacaoPort;
    private final AvaliacaoRepository avaliacaoRepository;
    private final ComentarioRepository comentarioRepository;
    private final Clock clock;

    public InteracaoService(PublicacaoPort publicacaoPort,
                            AvaliacaoRepository avaliacaoRepository,
                            ComentarioRepository comentarioRepository,
                            Clock clock) {
        this.publicacaoPort = publicacaoPort;
        this.avaliacaoRepository = avaliacaoRepository;
        this.comentarioRepository = comentarioRepository;
        this.clock = clock;
    }

    @Transactional
    public AvaliacaoResponse avaliarClareza(UUID publicacaoId, AvaliacaoRequest request) {
        PublicacaoResumoDTO publicacao = exigirPublicacaoAprovada(publicacaoId);

        if (request.avaliadorId().equals(publicacao.autorId())) {
            throw new RegraInteracaoException("Autoavaliação não permitida");
        }
        if (request.estrelas() < 1 || request.estrelas() > 5) {
            throw new RegraInteracaoException("A avaliação de clareza deve variar entre 1 e 5 estrelas.");
        }
        if (avaliacaoRepository.existsByPublicacaoIdAndAvaliadorId(publicacaoId, request.avaliadorId())) {
            throw new RegraInteracaoException("Este usuário já avaliou a clareza desta publicação.");
        }

        String observacao = (request.observacao() == null || request.observacao().isBlank())
                ? null
                : request.observacao().trim();

        AvaliacaoJpaEntity salva = avaliacaoRepository.save(new AvaliacaoJpaEntity(
                UUID.randomUUID(),
                publicacaoId,
                request.avaliadorId(),
                request.estrelas(),
                observacao,
                LocalDateTime.now(clock)
        ));
        return paraResponse(salva);
    }

    @Transactional
    public ComentarioResponse criarComentario(UUID publicacaoId, ComentarioRequest request) {
        exigirPublicacaoAprovada(publicacaoId);

        if (request.comentarioPaiId() != null
                && comentarioRepository.findByIdAndPublicacaoId(request.comentarioPaiId(), publicacaoId).isEmpty()) {
            throw new RegraInteracaoException(
                    "Comentário pai não encontrado nesta publicação: " + request.comentarioPaiId());
        }

        ComentarioJpaEntity salvo = comentarioRepository.save(new ComentarioJpaEntity(
                UUID.randomUUID(),
                publicacaoId,
                request.autorId(),
                request.comentarioPaiId(),
                request.conteudo().trim(),
                LocalDateTime.now(clock)
        ));
        return paraResponse(salvo);
    }

    @Transactional(readOnly = true)
    public List<ComentarioResponse> listarComentarios(UUID publicacaoId) {
        exigirPublicacaoExistente(publicacaoId);
        return comentarioRepository.findByPublicacaoIdOrderByCriadoEmAsc(publicacaoId).stream()
                .map(InteracaoService::paraResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AvaliacaoResponse> listarAvaliacoes(UUID publicacaoId) {
        exigirPublicacaoExistente(publicacaoId);
        return avaliacaoRepository.findByPublicacaoIdOrderByCriadoEmDesc(publicacaoId).stream()
                .map(InteracaoService::paraResponse)
                .toList();
    }

    private PublicacaoResumoDTO exigirPublicacaoExistente(UUID publicacaoId) {
        return publicacaoPort.buscarResumoPorId(publicacaoId)
                .orElseThrow(() -> new PublicacaoAlvoNaoEncontradaException(publicacaoId));
    }

    private PublicacaoResumoDTO exigirPublicacaoAprovada(UUID publicacaoId) {
        PublicacaoResumoDTO publicacao = exigirPublicacaoExistente(publicacaoId);
        if (!publicacao.estaAprovada()) {
            throw new RegraInteracaoException("Não é possível interagir com publicação não aprovada");
        }
        return publicacao;
    }

    private static AvaliacaoResponse paraResponse(AvaliacaoJpaEntity e) {
        return new AvaliacaoResponse(e.getId(), e.getPublicacaoId(), e.getAvaliadorId(),
                e.getEstrelas(), e.getObservacao(), e.getCriadoEm());
    }

    private static ComentarioResponse paraResponse(ComentarioJpaEntity e) {
        return new ComentarioResponse(e.getId(), e.getPublicacaoId(), e.getAutorId(),
                e.getComentarioPaiId(), e.getConteudo(), e.getCriadoEm());
    }
}
