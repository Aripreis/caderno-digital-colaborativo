# Caderno Digital Colaborativo (IFSP) — Arquitetura Distribuída (Fase 5)

Repositório do projeto **Caderno Digital Colaborativo** (IFSP Câmpus Guarulhos) contendo o **Monólito Modular** refatorado e o microsserviço extraído **`publicacao-service`**, com **Database per Service** e **Camada Anticorrupção (ACL)** via Spring `RestClient`.

- **Tag antes da extração (Fase 4 — Monólito Modular):** `monolito-modular`
- **Branch da arquitetura distribuída (Fase 5):** `projeto-final`

---

## 1. Estrutura do Repositório, Portas e Bancos de Dados

```text
caderno-digital-colaborativo/
├── docker-compose.yml        # Opcional: 2 instâncias PostgreSQL isoladas (5432 e 5433)
├── monolito/                 # Porta 8080 — Interação (HTTP Client + ACL) + 4 módulos Dummy
│   └── pacote: br.edu.ifsp.cadernodigital
└── publicacao-service/       # Porta 8081 — Microsserviço autônomo em Clean Architecture
    └── pacote: br.edu.ifsp.publicacao
```

| Serviço | Pasta | Porta | Banco Padrão (H2 isolado) | Banco Profile `docker` (PostgreSQL) | Swagger UI |
|---|---|---|---|---|---|
| **Monólito** | `monolito/` | `8080` | `jdbc:h2:mem:monolito_db` | `jdbc:postgresql://localhost:5432/monolito_db` | `http://localhost:8080/swagger-ui.html` |
| **Publicação Service** | `publicacao-service/` | `8081` | `jdbc:h2:mem:publicacao_db` | `jdbc:postgresql://localhost:5433/publicacao_db` | `http://localhost:8081/swagger-ui.html` |

### Camada Anticorrupção (ACL) no Monólito (`interacao.infrastructure.acl`)
- **`PublicacaoClientConfig`**: configura o `RestClient` apontando para `services.publicacao.url=http://localhost:8081` com timeouts explícitos (`connect-timeout-ms=2000`, `read-timeout-ms=3000`).
- **`PublicacaoExternalResponse`**: representa o JSON bruto retornado pelo `publicacao-service` (`GET /api/publicacoes/{id}/resumo`).
- **`PublicacaoAclTranslator`**: traduz o contrato externo para o modelo interno `PublicacaoInfo`, protegendo `InteracaoService` contra mudanças no microsserviço.
- **`PublicacaoHttpAdapter`**: implementa `PublicacaoPort`, convertendo `404` remoto em `404` local e falhas de rede/conexão (`ResourceAccessException`) em **`HTTP 503 Service Unavailable`**.

---

## 2. Como Executar os Dois Projetos

### Opção A — Execução imediata (H2 em memória independente por serviço)

Abra **dois terminais** na raiz do repositório:

**Terminal 1 — Subir o `publicacao-service` (porta `8081`):**
```bash
cd publicacao-service
mvn spring-boot:run
```

**Terminal 2 — Subir o `monolito` (porta `8080`):**
```bash
cd monolito
mvn spring-boot:run
```

### Opção B — Com bancos PostgreSQL separados via Docker Compose (profile `docker`)
```bash
docker compose up -d

# Terminal 1:
cd publicacao-service && mvn spring-boot:run -Dspring-boot.run.profiles=docker

# Terminal 2:
cd monolito && mvn spring-boot:run -Dspring-boot.run.profiles=docker
```

### Executar as Suítes Automatizadas (ArchUnit + Integração HTTP/ACL)
```bash
(cd publicacao-service && mvn test)
(cd monolito && mvn test)
```

---

## 3. Roteiro Ponta a Ponta com `curl`

Com `publicacao-service` (`8081`) e `monolito` (`8080`) rodando:

### Passo 1 — Criar uma nova publicação no `publicacao-service` (porta `8081`)
```bash
RESP=$(curl -s -X POST http://localhost:8081/api/publicacoes \
  -H "Content-Type: application/json" \
  -d '{
    "autorId": "aaaaaaaa-0000-0000-0000-000000000010",
    "disciplinaId": "cccccccc-0000-0000-0000-000000000001",
    "professorId": "bbbbbbbb-0000-0000-0000-000000000001",
    "turmaId": "dddddddd-0000-0000-0000-000000000001",
    "dataAula": "2026-12-10",
    "horarioAula": "19:00",
    "tipoMidia": "FOTO",
    "proporcao": "4:5",
    "tamanhoMb": 3.4,
    "legenda": "Lousa: Extração de Microsserviço e Camada Anticorrupção (ACL)",
    "textoAlternativo": "Esquema na lousa mostrando Monólito chamando Publicação via RestClient e ACL",
    "permitidaPeloProfessor": true,
    "exigeAprovacaoPrevia": false
  }')

echo "$RESP" | jq
PUBLICACAO_ID=$(echo "$RESP" | jq -r '.id')
echo "PUBLICACAO_ID=$PUBLICACAO_ID"
```
*(Observação: o `publicacao-service` também sobe com 2 publicações iniciais fixas no seed: `11111111-1111-1111-1111-111111111111` [`APROVADA`] e `22222222-2222-2222-2222-222222222222` [`PENDENTE_APROVACAO`]).*

---

### Passo 2 — Avaliar clareza e comentar pelo `monolito` (porta `8080` &rarr; HTTP `8081`)
O `monolito` consulta `GET http://localhost:8081/api/publicacoes/{id}/resumo` via `RestClient` + ACL antes de gravar no seu próprio banco (`monolito_db`):

```bash
# Avaliar clareza (5 estrelas) por outro aluno -> HTTP 201 Created
curl -i -X POST "http://localhost:8080/api/interacoes/publicacoes/$PUBLICACAO_ID/avaliacoes" \
  -H "Content-Type: application/json" \
  -d '{
    "avaliadorId": "aaaaaaaa-0000-0000-0000-000000000099",
    "estrelas": 5,
    "observacao": "Foto nítida e diagrama muito claro!"
  }'

# Criar comentário público -> HTTP 201 Created
curl -i -X POST "http://localhost:8080/api/interacoes/publicacoes/$PUBLICACAO_ID/comentarios" \
  -H "Content-Type: application/json" \
  -d '{
    "autorId": "aaaaaaaa-0000-0000-0000-000000000099",
    "conteudo": "Essa foto ajudou demais na revisão para o projeto final!"
  }'

# Listar comentários salvos no banco do monólito -> HTTP 200 OK
curl -s "http://localhost:8080/api/interacoes/publicacoes/$PUBLICACAO_ID/comentarios" | jq
```

---

### Passo 3 — Testar bloqueio de autoavaliação (`HTTP 422 Unprocessable Entity`)
Quando `avaliadorId` é igual ao `autorId` retornado pelo `publicacao-service`:
```bash
curl -i -X POST "http://localhost:8080/api/interacoes/publicacoes/$PUBLICACAO_ID/avaliacoes" \
  -H "Content-Type: application/json" \
  -d '{
    "avaliadorId": "aaaaaaaa-0000-0000-0000-000000000010",
    "estrelas": 5
  }'
```
Resposta esperada (`422 Unprocessable Entity`):
```json
{
  "status": 422,
  "erro": "Unprocessable Entity",
  "mensagem": "Autoavaliação não permitida",
  "timestamp": "2026-12-14T03:27:10.613588605Z",
  "caminho": "/api/interacoes/publicacoes/<PUBLICACAO_ID>/avaliacoes"
}
```

---

### Passo 4 — Experimento de Acoplamento Síncrono da Fase 6 (`HTTP 503 Service Unavailable`)
1. **Pare o `publicacao-service`** (no Terminal 1 pressione `Ctrl+C`).
2. Execute uma avaliação (ou comentário) no **`monolito` (`8080`)**:

```bash
curl -i -w "\nTempo total: %{time_total}s\n" \
  -X POST "http://localhost:8080/api/interacoes/publicacoes/11111111-1111-1111-1111-111111111111/avaliacoes" \
  -H "Content-Type: application/json" \
  -d '{
    "avaliadorId": "aaaaaaaa-0000-0000-0000-000000000099",
    "estrelas": 5,
    "observacao": "Tentativa com publicacao-service desligado"
  }'
```

Resposta devolvida pelo `monolito` (`HTTP 503 Service Unavailable`):
```json
{
  "status": 503,
  "erro": "Service Unavailable",
  "mensagem": "Serviço de Publicações (publicacao-service em http://localhost:8081) está indisponível ou não respondeu a tempo. Tente novamente mais tarde.",
  "timestamp": "2026-12-14T03:44:27.207934706Z",
  "caminho": "/api/interacoes/publicacoes/11111111-1111-1111-1111-111111111111/avaliacoes"
}
```

---

### Passo 5 — Endpoints Dummy do Monólito (`8080`)
```bash
curl -s http://localhost:8080/api/acesso/turmas-piloto | jq
curl -s http://localhost:8080/api/privacidade/disciplinas/cccccccc-0000-0000-0000-000000000001/politica | jq
curl -s http://localhost:8080/api/moderacao/denuncias/criticas | jq
curl -s http://localhost:8080/api/gamificacao/ranking | jq
```
