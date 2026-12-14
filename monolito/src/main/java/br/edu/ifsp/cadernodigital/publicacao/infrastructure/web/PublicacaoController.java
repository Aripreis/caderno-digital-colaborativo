package br.edu.ifsp.cadernodigital.publicacao.infrastructure.web;

import br.edu.ifsp.cadernodigital.publicacao.api.PublicacaoResumoDTO;
import br.edu.ifsp.cadernodigital.publicacao.application.command.AnexarArquivoCommand;
import br.edu.ifsp.cadernodigital.publicacao.application.command.DecidirAprovacaoCommand;
import br.edu.ifsp.cadernodigital.publicacao.application.command.RegistrarNotaProfessorCommand;
import br.edu.ifsp.cadernodigital.publicacao.application.usecase.AnexarArquivoUseCase;
import br.edu.ifsp.cadernodigital.publicacao.application.usecase.BuscarPublicacoesUseCase;
import br.edu.ifsp.cadernodigital.publicacao.application.usecase.ConsultarPublicacaoUseCase;
import br.edu.ifsp.cadernodigital.publicacao.application.usecase.CriarPublicacaoUseCase;
import br.edu.ifsp.cadernodigital.publicacao.application.usecase.DecidirAprovacaoUseCase;
import br.edu.ifsp.cadernodigital.publicacao.application.usecase.RegistrarNotaProfessorUseCase;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.Anexo;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.FiltroPublicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.Publicacao;
import br.edu.ifsp.cadernodigital.publicacao.infrastructure.web.dto.AnexoRequest;
import br.edu.ifsp.cadernodigital.publicacao.infrastructure.web.dto.AnexoResponse;
import br.edu.ifsp.cadernodigital.publicacao.infrastructure.web.dto.AprovacaoRequest;
import br.edu.ifsp.cadernodigital.publicacao.infrastructure.web.dto.CriarPublicacaoRequest;
import br.edu.ifsp.cadernodigital.publicacao.infrastructure.web.dto.NotaProfessorRequest;
import br.edu.ifsp.cadernodigital.publicacao.infrastructure.web.dto.PublicacaoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Adaptador de entrada (Interface Adapter) do contexto Publicação e Acervo Pedagógico.
 * Recebe/devolve apenas DTOs; delega toda a lógica aos casos de uso.
 * Este contrato é mantido após a extração para microsserviço.
 */
@RestController
@RequestMapping("/api/publicacoes")
@Tag(name = "Publicação e Acervo Pedagógico", description = "Módulo IMPLEMENTADO (Clean Architecture) — será extraído na Fase 5")
public class PublicacaoController {

    private final CriarPublicacaoUseCase criarPublicacao;
    private final AnexarArquivoUseCase anexarArquivo;
    private final DecidirAprovacaoUseCase decidirAprovacao;
    private final RegistrarNotaProfessorUseCase registrarNotaProfessor;
    private final BuscarPublicacoesUseCase buscarPublicacoes;
    private final ConsultarPublicacaoUseCase consultarPublicacao;

    public PublicacaoController(CriarPublicacaoUseCase criarPublicacao,
                                AnexarArquivoUseCase anexarArquivo,
                                DecidirAprovacaoUseCase decidirAprovacao,
                                RegistrarNotaProfessorUseCase registrarNotaProfessor,
                                BuscarPublicacoesUseCase buscarPublicacoes,
                                ConsultarPublicacaoUseCase consultarPublicacao) {
        this.criarPublicacao = criarPublicacao;
        this.anexarArquivo = anexarArquivo;
        this.decidirAprovacao = decidirAprovacao;
        this.registrarNotaProfessor = registrarNotaProfessor;
        this.buscarPublicacoes = buscarPublicacoes;
        this.consultarPublicacao = consultarPublicacao;
    }

    @PostMapping
    @Operation(summary = "Publicar foto da lousa ou vídeo explicativo (4:5, vídeo até 60s, até 50 MB)")
    public ResponseEntity<PublicacaoResponse> criar(@Valid @RequestBody CriarPublicacaoRequest request) {
        Publicacao publicacao = criarPublicacao.executar(PublicacaoWebMapper.paraCommand(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(publicacao.getId()).toUri();
        return ResponseEntity.created(location).body(PublicacaoWebMapper.paraResponse(publicacao));
    }

    @GetMapping
    @Operation(summary = "Buscar no acervo (somente APROVADAS) com filtros combinados opcionais")
    public List<PublicacaoResponse> buscar(
            @RequestParam(required = false) UUID disciplinaId,
            @RequestParam(required = false) UUID professorId,
            @RequestParam(required = false) UUID turmaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataAula,
            @RequestParam(required = false) String palavraChave) {
        FiltroPublicacao filtro = new FiltroPublicacao(disciplinaId, professorId, turmaId, dataAula, palavraChave);
        return buscarPublicacoes.buscarAprovadas(filtro).stream().map(PublicacaoWebMapper::paraResponse).toList();
    }

    @GetMapping("/pendentes")
    @Operation(summary = "Fila de aprovação prévia do professor (status PENDENTE_APROVACAO)")
    public List<PublicacaoResponse> pendentes(@RequestParam UUID professorId) {
        return buscarPublicacoes.listarPendentesDoProfessor(professorId).stream()
                .map(PublicacaoWebMapper::paraResponse).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar detalhes de uma publicação (404 se não existir)")
    public PublicacaoResponse consultar(@PathVariable UUID id) {
        return PublicacaoWebMapper.paraResponse(consultarPublicacao.executar(id));
    }

    @GetMapping("/{id}/resumo")
    @Operation(summary = "Resumo de contrato (PublicacaoResumoDTO) — usado por outros módulos/serviços")
    public PublicacaoResumoDTO resumo(@PathVariable UUID id) {
        return PublicacaoWebMapper.paraResumo(consultarPublicacao.executar(id));
    }

    @PostMapping("/{id}/anexos")
    @Operation(summary = "Anexar arquivo complementar (.pdf, .docx, .txt, .png, .jpg)")
    public ResponseEntity<AnexoResponse> anexar(@PathVariable UUID id, @Valid @RequestBody AnexoRequest request) {
        Anexo anexo = anexarArquivo.executar(
                new AnexarArquivoCommand(id, request.autorId(), request.nomeArquivo(), request.tamanhoMb()));
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/publicacoes/{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(location).body(PublicacaoWebMapper.paraResponse(anexo));
    }

    @PatchMapping("/{id}/aprovacao")
    @Operation(summary = "Professor aprova ou recusa (com justificativa) uma publicação pendente")
    public PublicacaoResponse decidirAprovacao(@PathVariable UUID id, @Valid @RequestBody AprovacaoRequest request) {
        Publicacao publicacao = decidirAprovacao.executar(
                new DecidirAprovacaoCommand(id, request.professorId(), request.decisao(), request.justificativa()));
        return PublicacaoWebMapper.paraResponse(publicacao);
    }

    @PatchMapping("/{id}/nota-professor")
    @Operation(summary = "Inserir Nota do Professor e/ou revisar a legenda")
    public PublicacaoResponse notaProfessor(@PathVariable UUID id, @Valid @RequestBody NotaProfessorRequest request) {
        Publicacao publicacao = registrarNotaProfessor.executar(
                new RegistrarNotaProfessorCommand(id, request.professorId(), request.notaProfessor(), request.legenda()));
        return PublicacaoWebMapper.paraResponse(publicacao);
    }
}
