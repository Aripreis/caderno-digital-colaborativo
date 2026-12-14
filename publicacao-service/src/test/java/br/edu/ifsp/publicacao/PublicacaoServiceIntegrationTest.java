package br.edu.ifsp.publicacao;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static br.edu.ifsp.publicacao.infrastructure.config.PublicacaoSeedDataLoader.ALUNO_AUTOR_ID;
import static br.edu.ifsp.publicacao.infrastructure.config.PublicacaoSeedDataLoader.DISCIPLINA_ID;
import static br.edu.ifsp.publicacao.infrastructure.config.PublicacaoSeedDataLoader.PROFESSOR_ID;
import static br.edu.ifsp.publicacao.infrastructure.config.PublicacaoSeedDataLoader.PUBLICACAO_APROVADA_ID;
import static br.edu.ifsp.publicacao.infrastructure.config.PublicacaoSeedDataLoader.TURMA_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PublicacaoServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Contrato /api/publicacoes: valida formato 4:5, vídeo <= 60s, tamanho <= 50MB e política docente (403)")
    void deveValidarRegrasAoCriarPublicacao() throws Exception {
        mockMvc.perform(post("/api/publicacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPublicacao("FOTO", "16:9", 3.0, null, true, false)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem", containsString("4:5")));

        mockMvc.perform(post("/api/publicacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPublicacao("VIDEO", "4:5", 15.0, 61, true, false)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem", containsString("60")));

        mockMvc.perform(post("/api/publicacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPublicacao("FOTO", "4:5", 51.0, null, true, false)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem", containsString("50.0")));

        mockMvc.perform(post("/api/publicacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPublicacao("FOTO", "4:5", 2.0, null, false, false)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Anexos, aprovação/recusa, Nota do Professor, busca filtrada e endpoint /resumo")
    void deveExecutarCicloCompletoDoMicrosservico() throws Exception {
        // Endpoint de resumo consumido pela ACL do monólito
        mockMvc.perform(get("/api/publicacoes/{id}/resumo", PUBLICACAO_APROVADA_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(PUBLICACAO_APROVADA_ID.toString()))
                .andExpect(jsonPath("$.status").value("APROVADA"));

        // Anexo válido vs executável
        mockMvc.perform(post("/api/publicacoes/{id}/anexos", PUBLICACAO_APROVADA_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "autorId": "%s", "nomeArquivo": "slides.pdf", "tamanhoMb": 2.0 }
                                """.formatted(ALUNO_AUTOR_ID)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/publicacoes/{id}/anexos", PUBLICACAO_APROVADA_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "autorId": "%s", "nomeArquivo": "script.sh", "tamanhoMb": 0.1 }
                                """.formatted(ALUNO_AUTOR_ID)))
                .andExpect(status().isUnprocessableEntity());

        // Criar vídeo pendente e aprovar
        MvcResult criado = mockMvc.perform(post("/api/publicacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPublicacao("VIDEO", "4:5", 10.0, 40, true, true)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDENTE_APROVACAO"))
                .andReturn();

        String videoId = objectMapper.readTree(criado.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(patch("/api/publicacoes/{id}/aprovacao", videoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "professorId": "%s", "decisao": "RECUSAR" }
                                """.formatted(PROFESSOR_ID)))
                .andExpect(status().isUnprocessableEntity());

        mockMvc.perform(patch("/api/publicacoes/{id}/aprovacao", videoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "professorId": "%s", "decisao": "APROVAR" }
                                """.formatted(PROFESSOR_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APROVADA"));

        // Nota do professor
        mockMvc.perform(patch("/api/publicacoes/{id}/nota-professor", PUBLICACAO_APROVADA_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "professorId": "%s",
                                  "notaProfessor": "Observem a separação Database per Service.",
                                  "legenda": "Lousa revisada: DDD Estratégico e Context Map"
                                }
                                """.formatted(PROFESSOR_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dataRevisaoLegenda", notNullValue()));

        // Busca retorna somente APROVADAS
        MvcResult busca = mockMvc.perform(get("/api/publicacoes")
                        .param("disciplinaId", DISCIPLINA_ID.toString())
                        .param("palavraChave", "Context Map"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andReturn();

        for (JsonNode item : objectMapper.readTree(busca.getResponse().getContentAsString())) {
            assertThat(item.get("status").asText()).isEqualTo("APROVADA");
        }
    }

    private static String jsonPublicacao(String tipoMidia, String proporcao, double tamanhoMb,
                                         Integer duracaoSegundos, boolean permitida, boolean exigeAprovacao) {
        String duracaoJson = duracaoSegundos == null ? "null" : duracaoSegundos.toString();
        return """
                {
                  "autorId": "%s",
                  "disciplinaId": "%s",
                  "professorId": "%s",
                  "turmaId": "%s",
                  "dataAula": "2026-12-10",
                  "horarioAula": "19:00",
                  "tipoMidia": "%s",
                  "proporcao": "%s",
                  "tamanhoMb": %s,
                  "duracaoSegundos": %s,
                  "legenda": "Explicação de aula presencial no IFSP",
                  "textoAlternativo": "Descrição acessível do material de aula",
                  "permitidaPeloProfessor": %s,
                  "exigeAprovacaoPrevia": %s
                }
                """.formatted(ALUNO_AUTOR_ID, DISCIPLINA_ID, PROFESSOR_ID, TURMA_ID,
                tipoMidia, proporcao, tamanhoMb, duracaoJson, permitida, exigeAprovacao);
    }
}
