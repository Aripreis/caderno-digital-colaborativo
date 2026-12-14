package br.edu.ifsp.cadernodigital.privacidade.controller;

import br.edu.ifsp.cadernodigital.privacidade.dto.PoliticaPrivacidadeDisciplinaDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Endpoint DUMMY do contexto Privacidade e Conformidade LGPD (US-PRO-01, HS2, HS8).
 * Retorna política docente fixa em memória, sem persistência nem regras de negócio.
 */
@RestController
@RequestMapping("/api/privacidade")
@Tag(name = "Privacidade e Conformidade LGPD (Dummy)", description = "Módulo DUMMY — dados fixos em memória")
public class PrivacidadeDummyController {

    @GetMapping("/disciplinas/{disciplinaId}/politica")
    @Operation(summary = "[DUMMY] Consultar política docente de permissão de fotos/vídeos da disciplina")
    public PoliticaPrivacidadeDisciplinaDTO consultarPolitica(@PathVariable UUID disciplinaId) {
        return new PoliticaPrivacidadeDisciplinaDTO(
                disciplinaId,
                UUID.fromString("bbbbbbbb-0000-0000-0000-000000000001"),
                true,
                true,
                true,
                "TERMO-IMAGEM-VOZ-IFSP-v1.2",
                LocalDate.of(2026, 8, 1)
        );
    }
}
