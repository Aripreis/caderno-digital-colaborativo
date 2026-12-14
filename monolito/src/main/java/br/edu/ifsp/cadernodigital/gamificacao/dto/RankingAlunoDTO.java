package br.edu.ifsp.cadernodigital.gamificacao.dto;

import java.util.List;
import java.util.UUID;

public record RankingAlunoDTO(
        int posicao,
        UUID alunoId,
        String prontuario,
        String nomeExibicao,
        int pontosTotais,
        int selosAprovadoProfessor,
        List<String> conquistas
) {
}
