package br.edu.ifsp.cadernodigital.moderacao.controller;

import br.edu.ifsp.cadernodigital.moderacao.dto.DenunciaCriticaDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Endpoint DUMMY do contexto Moderação e Governança Disciplinar (US-PRO-04, HS4, HS5).
 * Retorna casos críticos fixos em memória.
 */
@RestController
@RequestMapping("/api/moderacao")
@Tag(name = "Moderação e Governança Disciplinar (Dummy)", description = "Módulo DUMMY — dados fixos em memória")
public class ModeracaoDummyController {

    @GetMapping("/denuncias/criticas")
    @Operation(summary = "[DUMMY] Listar denúncias que atingiram limite crítico de sinalizações")
    public List<DenunciaCriticaDTO> listarDenunciasCriticas() {
        return List.of(
                new DenunciaCriticaDTO(
                        UUID.fromString("eeeeeeee-0000-0000-0000-000000000001"),
                        UUID.fromString("11111111-1111-1111-1111-111111111111"),
                        "Conteúdo ilegível / fora do tema da disciplina",
                        6,
                        "CRITICA",
                        "AGUARDANDO_REVISAO_DOCENTE",
                        LocalDateTime.of(2026, 12, 12, 21, 15)
                )
        );
    }
}
