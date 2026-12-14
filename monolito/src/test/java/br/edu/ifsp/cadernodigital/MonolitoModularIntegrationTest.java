package br.edu.ifsp.cadernodigital;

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

import java.util.UUID;

import static br.edu.ifsp.cadernodigital.publicacao.infrastructure.config.PublicacaoSeedDataLoader.ALUNO_AUTOR_ID;
import static br.edu.ifsp.cadernodigital.publicacao.infrastructure.config.PublicacaoSeedDataLoader.DISCIPLINA_ID;
import static br.edu.ifsp.cadernodigital.publicacao.infrastructure.config.PublicacaoSeedDataLoader.PROFESSOR_ID;
import static br.edu.ifsp.cadernodigital.publicacao.infrastructure.config.PublicacaoSeedDataLoader.PUBLICACAO_APROVADA_ID;
import static br.edu.ifsp.cadernodigital.publicacao.infrastructure.config.PublicacaoSeedDataLoader.PUBLICACAO_PENDENTE_ID;
import static br.edu.ifsp.cadernodigital.publicacao.infrastructure.config.PublicacaoSeedDataLoader.TURMA_ID;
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
class MonolitoModularIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Regras de Publicação: formato 4:5, limite de 60s, limite de 50MB e política docente (403)")
    void deveValidarRegrasObrigatoriasAoCriarPublicacao() throws Exception {
        // 1) Proporção diferente de 4:5 -> 422
        mockMvc.perform(post("/api/publicacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPublicacao("FOTO", "16:9", 3.0, null, true, false)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.mensagem", containsString("4:5")));

        // 2) Vídeo acima de 60s -> 422
        mockMvc.perform(post("/api/publicacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPublicacao("VIDEO", "4:5", 15.0, 61, true, false)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.mensagem", containsString("60")));

        // 3) Tamanho acima de 50 MB -> 422
        mockMvc.perform(post("/api/publicacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPublicacao("FOTO", "4:5", 50.5, null, true, false)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.mensagem", containsString("50.0")));

        // 4) Política docente proíbe fotos/vídeos -> 403
        mockMvc.perform(post("/api/publicacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPublicacao("FOTO", "4:5", 2.0, null, false, false)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        // 5) Vídeo válido com aprovação prévia exigida -> 201 PENDENTE_APROVACAO
        mockMvc.perform(post("/api/publicacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPublicacao("VIDEO", "4:5", 12.0, 45, true, true)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDENTE_APROVACAO"));
    }

    @Test
    @DisplayName("Anexos, Nota do Professor e Busca filtrada retornando apenas APROVADAS")
    void deveGerenciarAnexosNotaProfessorEBuscaFiltrada() throws Exception {
        // Anexo permitido (.pdf) -> 201
        mockMvc.perform(post("/api/publicacoes/{id}/anexos", PUBLICACAO_APROVADA_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "autorId": "%s",
                                  "nomeArquivo": "resumo-ddd.pdf",
                                  "tamanhoMb": 1.8
                                }
                                """.formatted(ALUNO_AUTOR_ID)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.extensao").value("pdf"));

        // Anexo executável (.exe) -> 422
        mockMvc.perform(post("/api/publicacoes/{id}/anexos", PUBLICACAO_APROVADA_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "autorId": "%s",
                                  "nomeArquivo": "instalador.exe",
                                  "tamanhoMb": 1.0
                                }
                                """.formatted(ALUNO_AUTOR_ID)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));

        // Nota do professor + revisão de legenda -> registra dataRevisaoLegenda
        mockMvc.perform(patch("/api/publicacoes/{id}/nota-professor", PUBLICACAO_APROVADA_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "professorId": "%s",
                                  "notaProfessor": "Excelente síntese! Lembrem que Shared Kernel exige coordenação alta.",
                                  "legenda": "Lousa revisada: padrões de DDD Estratégico e Context Map"
                                }
                                """.formatted(PROFESSOR_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notaProfessor", containsString("Shared Kernel")))
                .andExpect(jsonPath("$.dataRevisaoLegenda", notNullValue()));

        // Busca combinada retorna SOMENTE APROVADAS (não inclui vídeos PENDENTE_APROVACAO)
        MvcResult busca = mockMvc.perform(get("/api/publicacoes")
                        .param("disciplinaId", DISCIPLINA_ID.toString())
                        .param("professorId", PROFESSOR_ID.toString())
                        .param("turmaId", TURMA_ID.toString())
                        .param("palavraChave", "Context Map"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andReturn();

        JsonNode lista = objectMapper.readTree(busca.getResponse().getContentAsString());
        for (JsonNode item : lista) {
            org.assertj.core.api.Assertions.assertThat(item.get("status").asText()).isEqualTo("APROVADA");
        }
    }

    @Test
    @DisplayName("Fluxo de integração Interação -> PublicacaoPort (404, 422 não aprovada, 422 autoavaliação, 201 sucesso)")
    void deveValidarIntegracaoEntreInteracaoEPublicacaoViaPorta() throws Exception {
        UUID outroAluno = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000099");
        UUID inexistente = UUID.fromString("99999999-9999-9999-9999-999999999999");

        // 1) Publicação inexistente -> 404
        mockMvc.perform(post("/api/interacoes/publicacoes/{id}/comentarios", inexistente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "autorId": "%s", "conteudo": "Teste" }
                                """.formatted(outroAluno)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        // 2) Publicação PENDENTE_APROVACAO -> 422 ("Não é possível interagir com publicação não aprovada")
        mockMvc.perform(post("/api/interacoes/publicacoes/{id}/comentarios", PUBLICACAO_PENDENTE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "autorId": "%s", "conteudo": "Comentário antes da aprovação" }
                                """.formatted(outroAluno)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem").value("Não é possível interagir com publicação não aprovada"));

        // 3) Autoavaliação (avaliadorId == autorId da publicação) -> 422 ("Autoavaliação não permitida")
        mockMvc.perform(post("/api/interacoes/publicacoes/{id}/avaliacoes", PUBLICACAO_APROVADA_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "avaliadorId": "%s", "estrelas": 5 }
                                """.formatted(ALUNO_AUTOR_ID)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem").value("Autoavaliação não permitida"));

        // 4) Avaliação válida de colega -> 201
        mockMvc.perform(post("/api/interacoes/publicacoes/{id}/avaliacoes", PUBLICACAO_APROVADA_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "avaliadorId": "%s",
                                  "estrelas": 5,
                                  "observacao": "Foto muito nítida!"
                                }
                                """.formatted(outroAluno)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estrelas").value(5));

        // 5) Comentário público + listagem -> 201 e 200
        mockMvc.perform(post("/api/interacoes/publicacoes/{id}/comentarios", PUBLICACAO_APROVADA_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "autorId": "%s",
                                  "conteudo": "Obrigado por postar a lousa da aula de ontem!"
                                }
                                """.formatted(outroAluno)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.publicacaoId").value(PUBLICACAO_APROVADA_ID.toString()));

        mockMvc.perform(get("/api/interacoes/publicacoes/{id}/comentarios", PUBLICACAO_APROVADA_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @DisplayName("Fluxo de aprovação docente: recusar sem justificativa dá 422; aprovar libera interação")
    void deveExigirJustificativaAoRecusarELiberarInteracaoAoAprovar() throws Exception {
        // Cria um novo vídeo pendente para testar aprovação sem interferir no seed
        MvcResult criado = mockMvc.perform(post("/api/publicacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPublicacao("VIDEO", "4:5", 10.0, 30, true, true)))
                .andExpect(status().isCreated())
                .andReturn();

        String novoId = objectMapper.readTree(criado.getResponse().getContentAsString()).get("id").asText();

        // Recusar sem justificativa -> 422
        mockMvc.perform(patch("/api/publicacoes/{id}/aprovacao", novoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "professorId": "%s", "decisao": "RECUSAR" }
                                """.formatted(PROFESSOR_ID)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));

        // Aprovar pelo professor responsável -> 200 APROVADA
        mockMvc.perform(patch("/api/publicacoes/{id}/aprovacao", novoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "professorId": "%s", "decisao": "APROVAR" }
                                """.formatted(PROFESSOR_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APROVADA"));

        // Agora o módulo interacao consegue comentar via PublicacaoPort!
        mockMvc.perform(post("/api/interacoes/publicacoes/{id}/comentarios", novoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "autorId": "aaaaaaaa-0000-0000-0000-000000000055",
                                  "conteudo": "Vídeo aprovado pelo professor, ótima explicação!"
                                }
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Endpoints Dummy dos 4 módulos restantes respondem HTTP 200 com o contrato previsto")
    void deveResponderEndpointsDummy() throws Exception {
        mockMvc.perform(get("/api/acesso/turmas-piloto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(get("/api/privacidade/disciplinas/{id}/politica", DISCIPLINA_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disciplinaId").value(DISCIPLINA_ID.toString()));

        mockMvc.perform(get("/api/moderacao/denuncias/criticas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(get("/api/gamificacao/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].posicao").value(1));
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
