# Roteiro do vídeo (8 a 10 minutos)

Antes de gravar:
- `docker compose down -v` e depois `docker compose up -d --build` (banco limpo, só com os dados de exemplo).
- Deixe abertos: IntelliJ com o projeto, o Swagger no navegador e o Postman com a coleção importada.
- Use `127.0.0.1` no lugar de `localhost`.

---

### 1. Apresentação (30 s)
"Meu nome é Newton, este é o projeto final de Programação para Web II: a API **Avaliador de Projetos**. Ela cadastra projetos acadêmicos e alunos, e os professores avaliam os projetos. A API calcula a nota final, o resultado e o ranking."

### 2. Tecnologias e estrutura (1 min 30 s) — IntelliJ
- Abra o `pom.xml` e aponte: Web, Data JPA, Validation, Security, java-jwt, Flyway, PostgreSQL, springdoc, Lombok.
- Mostre os pacotes: `controller → service → model (entidade, DTO, repository) → infra`.
- Abra a `Avaliacao.java` e mostre o `calcularNotaFinal` (regra de negócio na entidade).
- Abra um DTO (`DadosCadastroAvaliacao`) e mostre as validações `@DecimalMin` / `@DecimalMax`.

### 3. Banco e Flyway (1 min)
- Mostre a pasta `db/migration` com V1 a V5.
- Abra a V4: `CHECK` de 0 a 10 e `UNIQUE (projeto_id, avaliador_id)`.
- Comente: "o `ddl-auto` está como `validate`, então quem cria o banco é o Flyway e o Hibernate só confere."
- Opcional: no DBeaver (porta 5433), mostre a tabela `flyway_schema_history`.

### 4. Docker (1 min) — terminal
- Mostre o `Dockerfile` (duas etapas: build com Maven e imagem final só com o JRE).
- Mostre o `docker-compose.yml` (serviço `db` com healthcheck e serviço `api`).
- Rode `docker compose ps` e mostre os dois containers `Up` / `healthy`.

### 5. Segurança (1 min 30 s) — Swagger
- Abra o Swagger e mostre os grupos 1 a 5.
- Execute `GET /projeto` **sem** token → **401** com a mensagem em JSON.
- `POST /login` com `aluno@teste` / `123456` → copie o token → **Authorize**.
- Tente `POST /projeto` com o token do aluno → **403**.
- Mostre o `SecurityConfig` no IntelliJ (tabela de quem pode o quê) e o `AutenticacaoFilter`.
- Opcional: cole o token em jwt.io e mostre `sub`, `ROLE` e `exp`.

### 6. Postman — coleção completa (2 min)
- Mostre as 6 pastas e uma requisição com a aba **Tests**.
- Clique em **Run** na coleção e execute tudo.
- Mostre o resultado: todos os testes passando.
- Comente alguns casos: avaliação com nota final 8.75; avaliar duas vezes → 409; projeto sem alunos → 422; outro professor alterando a nota → 403.

### 7. Regras de negócio em destaque (1 min)
- No Postman (ou Swagger), mostre `GET /projeto/1` (integrantes + média).
- Mostre `GET /projeto/1/resultado` → `APROVADO`.
- Mostre `GET /projeto/ranking?ano=2026&semestre=2`.

### 8. Encerramento (30 s)
"O código está no GitHub (mostre o link), com o README explicando como rodar, as regras e a coleção do Postman. Obrigado!"
