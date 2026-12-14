package br.edu.ifsp.cadernodigital;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testa o fluxo HTTP real do Monólito -> RestClient -> Camada Anticorrupção (ACL),
 * incluindo tradução de contrato, erro 404 remoto, regras 422 e falha de rede HTTP 503
 * quando o microsserviço remoto é desligado.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MonolitoHttpAclIntegrationTest {

    private static final UUID PUBLICACAO_APROVADA_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID PUBLICACAO_PENDENTE_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID PUBLICACAO_INEXISTENTE_ID = UUID.fromString("99999999-9999-9999-9999-999999999999");
    private static final UUID ALUNO_AUTOR_ID = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001");
    private static final UUID OUTRO_ALUNO_ID = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000002");
    private static final UUID DISCIPLINA_ID = UUID.fromString("cccccccc-0000-0000-0000-000000000001");

    private static HttpServer fakePublicacaoServer;
    private static int serverPort;

    static {
        try {
            fakePublicacaoServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            fakePublicacaoServer.createContext("/api/publicacoes", exchange -> {
                String path = exchange.getRequestURI().getPath();
                int statusCode;
                String responseJson;

                if (path.contains(PUBLICACAO_APROVADA_ID.toString())) {
                    statusCode = 200;
                    // Inclui campo extra desconhecido para provar tolerância da ACL (@JsonIgnoreProperties)
                    responseJson = """
                            {
                              "id": "%s",
                              "autorId": "%s",
                              "status": "APROVADA",
                              "tipoMidia": "FOTO",
                              "campoNovoDoMicrosservico": "ignorado-pela-acl"
                            }
                            """.formatted(PUBLICACAO_APROVADA_ID, ALUNO_AUTOR_ID);
                } else if (path.contains(PUBLICACAO_PENDENTE_ID.toString())) {
                    statusCode = 200;
                    responseJson = """
                            {
                              "id": "%s",
                              "autorId": "%s",
                              "status": "PENDENTE_APROVACAO",
                              "tipoMidia": "VIDEO"
                            }
                            """.formatted(PUBLICACAO_PENDENTE_ID, ALUNO_AUTOR_ID);
                } else {
                    statusCode = 404;
                    responseJson = """
                            { "status": 404, "erro": "Not Found", "mensagem": "Publicação não encontrada" }
                            """;
                }

                byte[] bytes = responseJson.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(statusCode, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            });
            fakePublicacaoServer.start();
            serverPort = fakePublicacaoServer.getAddress().getPort();
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao iniciar servidor HTTP fake para teste da ACL", e);
        }
    }

    @DynamicPropertySource
    static void configurarPropriedades(DynamicPropertyRegistry registry) {
        registry.add("services.publicacao.url", () -> "http://127.0.0.1:" + serverPort);
        registry.add("services.publicacao.connect-timeout-ms", () -> 500);
        registry.add("services.publicacao.read-timeout-ms", () -> 1000);
    }

    @AfterAll
    static void encerrar() {
        if (fakePublicacaoServer != null) {
            fakePublicacaoServer.stop(0);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    @Order(1)
    @DisplayName("1. Integração HTTP via ACL: 404 remoto, 422 não aprovada, 422 autoavaliação e 201 sucesso")
    void deveIntegrarViaHttpEAclComSucessoERegrasDeNegocio() throws Exception {
        // 404 do microsserviço -> 404 no monólito
        mockMvc.perform(post("/api/interacoes/publicacoes/{id}/comentarios", PUBLICACAO_INEXISTENTE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "autorId": "%s", "conteudo": "Teste 404" }
                                """.formatted(OUTRO_ALUNO_ID)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        // PENDENTE_APROVACAO traduzido pela ACL -> 422
        mockMvc.perform(post("/api/interacoes/publicacoes/{id}/comentarios", PUBLICACAO_PENDENTE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "autorId": "%s", "conteudo": "Comentário bloqueado" }
                                """.formatted(OUTRO_ALUNO_ID)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem").value("Não é possível interagir com publicação não aprovada"));

        // Autoavaliação bloqueada -> 422
        mockMvc.perform(post("/api/interacoes/publicacoes/{id}/avaliacoes", PUBLICACAO_APROVADA_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "avaliadorId": "%s", "estrelas": 5 }
                                """.formatted(ALUNO_AUTOR_ID)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem").value("Autoavaliação não permitida"));

        // Avaliação válida -> 201
        mockMvc.perform(post("/api/interacoes/publicacoes/{id}/avaliacoes", PUBLICACAO_APROVADA_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "avaliadorId": "%s", "estrelas": 5, "observacao": "Ótima lousa!" }
                                """.formatted(OUTRO_ALUNO_ID)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estrelas").value(5));

        // Comentário público + listagem -> 201 e 200
        mockMvc.perform(post("/api/interacoes/publicacoes/{id}/comentarios", PUBLICACAO_APROVADA_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "autorId": "%s", "conteudo": "Integração HTTP funcionando ponta a ponta!" }
                                """.formatted(OUTRO_ALUNO_ID)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/interacoes/publicacoes/{id}/comentarios", PUBLICACAO_APROVADA_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    @Order(2)
    @DisplayName("2. Endpoints Dummy continuam respondendo HTTP 200")
    void deveManterEndpointsDummyAtivos() throws Exception {
        mockMvc.perform(get("/api/acesso/turmas-piloto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
        mockMvc.perform(get("/api/privacidade/disciplinas/{id}/politica", DISCIPLINA_ID))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/moderacao/denuncias/criticas"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/gamificacao/ranking"))
                .andExpect(status().isOk());
    }

    @Test
    @Order(3)
    @DisplayName("3. Acoplamento Síncrono (Fase 6): desligar publicacao-service faz monólito devolver HTTP 503 claro")
    void deveRetornar503QuandoPublicacaoServiceEstiverForaDoAr() throws Exception {
        // Desliga o servidor remoto simulando queda do publicacao-service
        fakePublicacaoServer.stop(0);
        fakePublicacaoServer = null;

        mockMvc.perform(post("/api/interacoes/publicacoes/{id}/comentarios", PUBLICACAO_APROVADA_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "autorId": "%s", "conteudo": "Tentativa com microsserviço desligado" }
                                """.formatted(OUTRO_ALUNO_ID)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.erro").value("Service Unavailable"))
                .andExpect(jsonPath("$.mensagem", containsString("publicacao-service")));
    }
}
