package br.edu.ifsp.cadernodigital.gamificacao.controller;

import br.edu.ifsp.cadernodigital.gamificacao.dto.RankingAlunoDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Endpoint DUMMY do contexto Gamificação e Reconhecimento Institucional (US6, US7, US8, HS6, HS7, HS13).
 * Retorna ranking fixo em memória.
 */
@RestController
@RequestMapping("/api/gamificacao")
@Tag(name = "Gamificação e Reconhecimento (Dummy)", description = "Módulo DUMMY — dados fixos em memória")
public class GamificacaoDummyController {

    @GetMapping("/ranking")
    @Operation(summary = "[DUMMY] Consultar ranking de colaboração dos estudantes do IFSP")
    public List<RankingAlunoDTO> consultarRanking() {
        return List.of(
                new RankingAlunoDTO(
                        1,
                        UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001"),
                        "GU3053946",
                        "Antônio Henrique",
                        420,
                        4,
                        List.of("Escriba da Turma", "Explicador 4:5")
                ),
                new RankingAlunoDTO(
                        2,
                        UUID.fromString("aaaaaaaa-0000-0000-0000-000000000002"),
                        "GU3054993",
                        "Alana Pereira",
                        385,
                        3,
                        List.of("Revisora Colaborativa")
                ),
                new RankingAlunoDTO(
                        3,
                        UUID.fromString("aaaaaaaa-0000-0000-0000-000000000003"),
                        "GU3055612",
                        "Arthur Oliveira",
                        310,
                        2,
                        List.of("Primeira Lousa")
                )
        );
    }
}
