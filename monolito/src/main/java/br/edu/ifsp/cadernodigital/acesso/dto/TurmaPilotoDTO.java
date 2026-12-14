package br.edu.ifsp.cadernodigital.acesso.dto;

import java.util.UUID;

public record TurmaPilotoDTO(
        UUID turmaId,
        String codigoTurma,
        UUID disciplinaId,
        String nomeDisciplina,
        UUID professorId,
        String nomeProfessor,
        String semestre,
        boolean pilotoAtivo
) {
}
