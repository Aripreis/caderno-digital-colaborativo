# Caderno Digital Colaborativo (IFSP) — Fase 4: Monólito Modular

Backend da Fase 4 do projeto **Caderno Digital Colaborativo** (IFSP Câmpus Guarulhos), estruturado como **Monólito Modular** em Java 21 + Spring Boot 3.3, preparado para a extração do contexto **Publicação e Acervo Pedagógico (`publicacao`)** na Fase 5.

---

## 1. Stack e Configuração
- **Java 21**, **Spring Boot 3.3.6** (Web, Data JPA, Validation), **H2 Database** em memória, **Springdoc OpenAPI (Swagger)** e **ArchUnit** (testes automatizados de fronteiras).
- **Pasta do projeto:** `monolito/`
- **Porta HTTP:** `8080`
- **Banco H2 em memória:** `jdbc:h2:mem:monolito_db` (Console em `http://localhost:8080/h2-console`, usuário `sa`, senha vazia)
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`

---

## 2. Organização de Pacotes (Bounded Contexts)

```text
br.edu.ifsp.cadernodigital
├── acesso          (Dummy - Acesso e Gestão Acadêmica / Turmas Piloto)
├── privacidade     (Dummy - Privacidade e Conformidade LGPD)
├── publicacao      (IMPLEMENTADO em Clean Architecture - candidato à extração na Fase 5)
│   ├── api             -> Porta pública (PublicacaoPort) e DTO de contrato (PublicacaoResumoDTO)
│   ├── domain          -> Entidades puras (Publicacao, Anexo), enums, exceções e porta PublicacaoRepository
│   ├── application     -> Casos de uso puros (sem Spring/JPA) e Commands
│   └── infrastructure  -> REST Controller, DTOs Web, JPA Entities + Mappers, PublicacaoPortLocalAdapter e Seed
├── interacao       (IMPLEMENTADO - Fluxo chamador que consome exclusivamente PublicacaoPort)
├── moderacao       (Dummy - Moderação e Governança Disciplinar)
├── gamificacao     (Dummy - Gamificação e Reconhecimento Institucional)
└── shared          (Kernel técnico transversal: NegocioException, GlobalExceptionHandler, OpenAPI/Clock)
```

### Regras de Fronteira Garantidas por ArchUnit (`FronteirasArquiteturaTest`)
1. Nenhum módulo importa `repository`, `service`, `entity`, `domain`, `application` ou `infrastructure` de outro módulo.
2. `interacao` comunica-se com `publicacao` **exclusivamente** via `br.edu.ifsp.cadernodigital.publicacao.api.PublicacaoPort` + `PublicacaoResumoDTO`.
3. Zero relacionamentos JPA (`@ManyToOne`, `@OneToMany`) entre entidades de módulos distintos (referências cruzadas apenas por `UUID`).
4. Entidades JPA nunca são expostas nos Controllers REST (uso estrito de `record` DTOs com Bean Validation).
5. Em `publicacao`, `domain` e `application` são 100% livres de Spring e JPA (Regra de Dependência da Clean Architecture).

---

## 3. Como Executar e Testar

```bash
cd monolito

# Rodar testes de arquitetura (ArchUnit) + testes de integração
mvn test

# Subir o monólito na porta 8080
mvn spring-boot:run
```

---

## 4. Carga Inicial (Seed Automático)

Ao subir, `PublicacaoSeedDataLoader` insere duas publicações com IDs fixos para testes imediatos:

| Recurso | UUID | Detalhe |
|---|---|---|
| Publicação **APROVADA** (Foto 4:5) | `11111111-1111-1111-1111-111111111111` | Pronta para receber comentários, anexos e avaliações |
| Publicação **PENDENTE_APROVACAO** (Vídeo 4:5, 52s) | `22222222-2222-2222-2222-222222222222` | Bloqueada para interação até aprovação docente |
| Aluno Autor | `aaaaaaaa-0000-0000-0000-000000000001` | Autor das duas publicações iniciais |
| Professor Responsável | `bbbbbbbb-0000-0000-0000-000000000001` | Professor da aula / disciplina |
| Disciplina | `cccccccc-0000-0000-0000-000000000001` | APIs e Microsserviços |
| Turma | `dddddddd-0000-0000-0000-000000000001` | BES-2026-NOT |

---

## 5. Roteiro Rápido de Requisições (`curl`)

### 5.1. Consultar acervo com filtros combinados (somente `APROVADA`)
```bash
curl -s "http://localhost:8080/api/publicacoes?disciplinaId=cccccccc-0000-0000-0000-000000000001&palavraChave=DDD" | jq
```

### 5.2. Tentar interagir com publicação `PENDENTE_APROVACAO` (retorna HTTP 422)
```bash
curl -i -X POST http://localhost:8080/api/interacoes/publicacoes/22222222-2222-2222-2222-222222222222/comentarios \
  -H "Content-Type: application/json" \
  -d '{"autorId":"aaaaaaaa-0000-0000-0000-000000000002","conteudo":"Excelente vídeo!"}'
```

### 5.3. Tentar autoavaliação na própria publicação (retorna HTTP 422)
```bash
curl -i -X POST http://localhost:8080/api/interacoes/publicacoes/11111111-1111-1111-1111-111111111111/avaliacoes \
  -H "Content-Type: application/json" \
  -d '{"avaliadorId":"aaaaaaaa-0000-0000-0000-000000000001","estrelas":5}'
```

### 5.4. Avaliar clareza e comentar em publicação `APROVADA` (fluxo `InteracaoService -> PublicacaoPort`)
```bash
curl -s -X POST http://localhost:8080/api/interacoes/publicacoes/11111111-1111-1111-1111-111111111111/avaliacoes \
  -H "Content-Type: application/json" \
  -d '{"avaliadorId":"aaaaaaaa-0000-0000-0000-000000000002","estrelas":5,"observacao":"Lousa super legível!"}' | jq

curl -s -X POST http://localhost:8080/api/interacoes/publicacoes/11111111-1111-1111-1111-111111111111/comentarios \
  -H "Content-Type: application/json" \
  -d '{"autorId":"aaaaaaaa-0000-0000-0000-000000000002","conteudo":"Muito obrigado por compartilhar o esquema do Context Map!"}' | jq
```

### 5.5. Aprovar o vídeo pendente pelo professor responsável
```bash
curl -s -X PATCH http://localhost:8080/api/publicacoes/22222222-2222-2222-2222-222222222222/aprovacao \
  -H "Content-Type: application/json" \
  -d '{"professorId":"bbbbbbbb-0000-0000-0000-000000000001","decisao":"APROVAR"}' | jq
```

### 5.6. Endpoints Dummy
```bash
curl -s http://localhost:8080/api/acesso/turmas-piloto | jq
curl -s http://localhost:8080/api/privacidade/disciplinas/cccccccc-0000-0000-0000-000000000001/politica | jq
curl -s http://localhost:8080/api/moderacao/denuncias/criticas | jq
curl -s http://localhost:8080/api/gamificacao/ranking | jq
```
