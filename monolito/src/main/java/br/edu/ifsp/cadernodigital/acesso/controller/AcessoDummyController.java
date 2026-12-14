package br.edu.ifsp.cadernodigital.acesso.controller;

import br.edu.ifsp.cadernodigital.acesso.dto.TurmaPilotoDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Endpoint DUMMY do contexto Acesso e Gestão Acadêmica (SUAP / Turmas Piloto - HS1, US7, US8).
 * Retorna dados fixos em memória para demonstrar o contrato e a fronteira do módulo.
 */
@RestController
@RequestMapping("/api/acesso")
@Tag(name = "Acesso e Gestão Acadêmica (Dummy)", description = "Módulo DUMMY — dados fixos em memória")
public class AcessoDummyController {

    @GetMapping("/turmas-piloto")
    @Operation(summary = "[DUMMY] Listar turmas e disciplinas selecionadas para o piloto do IFSP")
    public List<TurmaPilotoDTO> listarTurmasPiloto() {
        return List.of(
                new TurmaPilotoDTO(
                        UUID.fromString("dddddddd-0000-0000-0000-000000000001"),
                        "BES-2026-NOT",
                        UUID.fromString("cccccccc-0000-0000-0000-000000000001"),
                        "APIs e Microsserviços",
                        UUID.fromString("bbbbbbbb-0000-0000-0000-000000000001"),
                        "Prof. Giovani Fonseca",
                        "2026.2",
                        true
                ),
                new TurmaPilotoDTO(
                        UUID.fromString("dddddddd-0000-0000-0000-000000000002"),
                        "ADS-2026-MAT",
                        UUID.fromString("cccccccc-0000-0000-0000-000000000002"),
                        "Engenharia de Software II",
                        UUID.fromString("bbbbbbbb-0000-0000-0000-000000000002"),
                        "Profa. Mariana Costa",
                        "2026.2",
                        true
                )
        );
    }
}
