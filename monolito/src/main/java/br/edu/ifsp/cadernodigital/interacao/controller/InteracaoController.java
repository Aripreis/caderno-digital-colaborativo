package br.edu.ifsp.cadernodigital.interacao.controller;

import br.edu.ifsp.cadernodigital.interacao.dto.AvaliacaoRequest;
import br.edu.ifsp.cadernodigital.interacao.dto.AvaliacaoResponse;
import br.edu.ifsp.cadernodigital.interacao.dto.ComentarioRequest;
import br.edu.ifsp.cadernodigital.interacao.dto.ComentarioResponse;
import br.edu.ifsp.cadernodigital.interacao.service.InteracaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Controller REST do contexto Interação e Avaliação Colaborativa (fluxo chamador de {@code publicacao}).
 */
@RestController
@RequestMapping("/api/interacoes/publicacoes/{publicacaoId}")
@Tag(name = "Interação e Avaliação Colaborativa", description = "Módulo IMPLEMENTADO — consome PublicacaoPort para validar interações")
public class InteracaoController {

    private final InteracaoService service;

    public InteracaoController(InteracaoService service) {
        this.service = service;
    }

    @PostMapping("/avaliacoes")
    @Operation(summary = "Avaliar clareza/qualidade da publicação (1 a 5 estrelas, trava contra autoavaliação)")
    public ResponseEntity<AvaliacaoResponse> avaliar(@PathVariable UUID publicacaoId,
                                                     @Valid @RequestBody AvaliacaoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.avaliarClareza(publicacaoId, request));
    }

    @GetMapping("/avaliacoes")
    @Operation(summary = "Listar avaliações de clareza/qualidade de uma publicação")
    public List<AvaliacaoResponse> listarAvaliacoes(@PathVariable UUID publicacaoId) {
        return service.listarAvaliacoes(publicacaoId);
    }

    @PostMapping("/comentarios")
    @Operation(summary = "Publicar comentário público vinculado à publicação (sem chat privado)")
    public ResponseEntity<ComentarioResponse> comentar(@PathVariable UUID publicacaoId,
                                                       @Valid @RequestBody ComentarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarComentario(publicacaoId, request));
    }

    @GetMapping("/comentarios")
    @Operation(summary = "Listar comentários públicos de uma publicação")
    public List<ComentarioResponse> listarComentarios(@PathVariable UUID publicacaoId) {
        return service.listarComentarios(publicacaoId);
    }
}
