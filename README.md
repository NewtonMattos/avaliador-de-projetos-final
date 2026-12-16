# Avaliador de Projetos — API REST

Projeto final da disciplina **Programação para Web II** (Sistemas para Internet — UFSM), Prof. Alencar.

API REST para cadastrar **projetos acadêmicos**, vincular **alunos** e registrar as **avaliações** feitas pelos professores. A API calcula a nota final de cada avaliação, o resultado de cada projeto (aprovado ou reprovado) e o ranking do semestre.

| | |
|---|---|
| **Aluno** | Newton Mattos |
| **Swagger** | `http://127.0.0.1:8081/avaliador-de-projetos/swagger-ui.html` |
| **Coleção Postman** | [`postman/Avaliador-de-Projetos.postman_collection.json`](postman/Avaliador-de-Projetos.postman_collection.json) |
| **Vídeo** | _(colocar o link aqui)_ |

---

## Tecnologias (todas as vistas em aula)

| Aula | Tecnologia | Onde está no projeto |
|---|---|---|
| 01 | **Spring Boot 3.2 / Java 17 / Maven** | `pom.xml` |
| 01 | **API REST** (`@RestController`, `ResponseEntity`, status HTTP corretos) | `controller/` |
| 01 | **Spring Data JPA / Hibernate** (entidades, `@Embedded`, `@ManyToOne`, repositórios) | `model/*/` |
| 01 | **Flyway** (migrations versionadas, `ddl-auto=validate`) | `src/main/resources/db/migration/` |
| 01 | **Swagger / OpenAPI** (springdoc, `@Operation`, `@ApiResponses`, `@Schema`) | todos os controllers e DTOs |
| 02 | **DTOs com records** (entrada e saída separadas da entidade) | `model/*/Dados*.java` |
| 02 | **Bean Validation** (`@NotBlank`, `@Email`, `@Pattern`, `@DecimalMin`...) | DTOs de cadastro |
| 02 | **Tratamento centralizado de erros** (`@RestControllerAdvice`) | `infra/TratadorDeErros.java` |
| 02 | **`UriComponentsBuilder`** (header `Location` no 201) | todos os `POST` |
| 03 | **Spring Security + JWT** (login, filtro, BCrypt, perfis) | `infra/security/`, `AutenticacaoController` |
| Docker | **Dockerfile multi-stage + Docker Compose** (API + PostgreSQL) | `Dockerfile`, `docker-compose.yml` |
| — | **PostgreSQL** | banco da aplicação |
| — | **Postman** (coleção com 65 requisições e testes automáticos) | `postman/` |

Além do que foi pedido: paginação e ordenação (`Pageable`), `@EntityGraph` para evitar N+1, UUID como identificador público, `@Transactional` nos services, respostas de erro em um formato JSON único (inclusive 401/403 do Spring Security) e testes unitários da regra de nota.

---

## Arquitetura

```
br.csi.avaliadordeprojetos
├── controller/        -> recebe a requisição HTTP e devolve ResponseEntity
├── service/           -> regras de negócio e transações (@Transactional)
├── model/
│   ├── aluno/         -> Aluno, Endereco (@Embeddable), DTOs, AlunoRepository
│   ├── projeto/       -> Projeto, DTOs, ProjetoRepository
│   ├── avaliacao/     -> Avaliacao, DTOs, AvaliacaoRepository (ranking em JPQL)
│   └── usuario/       -> Usuario, Perfil, DTOs, UsuarioRepository
└── infra/
    ├── TratadorDeErros, DadosErro   -> erros padronizados
    ├── exception/                   -> exceções de negócio (404, 409, 422, 403)
    └── security/                    -> SecurityConfig, AutenticacaoFilter, TokenServiceJWT
```

Fluxo de uma requisição: **Filtro JWT → SecurityConfig (autorização) → Controller → Service → Repository → PostgreSQL**.

## Modelo de dados

```mermaid
erDiagram
    PROJETOS ||--o{ ALUNOS : "tem (0..5)"
    PROJETOS ||--o{ AVALIACOES : recebe
    USUARIOS ||--o{ AVALIACOES : "faz (avaliador)"

    ALUNOS {
        bigint id PK
        uuid uuid UK
        varchar nome
        varchar matricula UK
        varchar email UK
        varchar logradouro_numero_bairro_cep_cidade_uf "endereço embutido"
        bigint projeto_id FK
    }
    PROJETOS {
        bigint id PK
        uuid uuid UK
        varchar nome
        varchar descricao
        int ano
        int semestre "1 ou 2"
    }
    USUARIOS {
        bigint id PK
        varchar nome
        varchar login UK
        varchar senha "BCrypt"
        varchar permissao "ROLE_ADMIN / PROFESSOR / ALUNO"
    }
    AVALIACOES {
        bigint id PK
        uuid uuid UK
        bigint projeto_id FK
        bigint avaliador_id FK
        numeric nota_inovacao
        numeric nota_funcionalidade
        numeric nota_apresentacao
        numeric nota_documentacao
        numeric nota_final "média calculada"
        varchar comentario
        timestamp data_avaliacao
    }
```

### Migrations (Flyway)

| Versão | O que faz |
|---|---|
| `V1__create-table-alunos.sql` | tabela `alunos` com endereço embutido e `uuid` |
| `V2__create-table-projetos.sql` | tabela `projetos`, FK `alunos.projeto_id`, índices e `CHECK` de ano/semestre |
| `V3__create-table-usuarios.sql` | tabela `usuarios` + 3 usuários iniciais com senha BCrypt |
| `V4__create-table-avaliacoes.sql` | tabela `avaliacoes` com `CHECK` 0–10 e `UNIQUE (projeto_id, avaliador_id)` |
| `V5__insert-dados-exemplo.sql` | projetos, alunos e avaliações de exemplo para a demonstração |

---

## Regras de negócio

| Regra | Resposta |
|---|---|
| Nota final = média dos 4 critérios, com 2 casas (6,375 → 6,38) | calculada pela API |
| Cada avaliador avalia o mesmo projeto **uma vez só** | **409** |
| Projeto **sem alunos** não pode ser avaliado | **422** |
| Só o **autor** da avaliação ou um **ADMIN** pode alterar/excluir | **403** |
| Projeto tem no máximo **5 alunos** | **422** |
| Não pode haver dois projetos com o mesmo nome no mesmo ano/semestre | **409** |
| Matrícula, e-mail do aluno e login do usuário são únicos | **409** |
| Projeto com alunos ou avaliações não pode ser excluído | **409** |
| Usuário que já avaliou não pode ser excluído; o admin não exclui a si mesmo | **409** / **422** |
| Situação do projeto: média ≥ 7 → `APROVADO`; < 7 → `REPROVADO`; sem notas → `SEM_AVALIACAO` | `GET /projeto/{id}/resultado` |

## Perfis e permissões (Spring Security)

| Rota | ADMIN | PROFESSOR | ALUNO | Sem token |
|---|:---:|:---:|:---:|:---:|
| `POST /login`, Swagger | ✅ | ✅ | ✅ | ✅ |
| `GET` em projetos, alunos, avaliações, resultado, ranking | ✅ | ✅ | ✅ | 401 |
| `POST/PUT/DELETE` em projetos e alunos | ✅ | ✅ | 403 | 401 |
| `POST /avaliacao` | ✅ | ✅ | 403 | 401 |
| `PUT/DELETE /avaliacao/{id}` | ✅ | ✅ (só as suas) | 403 | 401 |
| `GET /usuario/me` | ✅ | ✅ | ✅ | 401 |
| `/usuario/**` | ✅ | 403 | 403 | 401 |

**Usuários iniciais** (criados pela migration V3, senha `123456`): `admin@teste`, `professor@teste`, `aluno@teste`.

---

## Endpoints

Base: `http://127.0.0.1:8081/avaliador-de-projetos`

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| POST | `/login` | login, devolve o token JWT | 200 |
| GET | `/usuario/me` | usuário do token | 200 |
| POST | `/usuario` | cadastra usuário | 201 |
| GET | `/usuario` | lista usuários | 200 |
| GET | `/usuario/{id}` | busca usuário | 200 |
| PUT | `/usuario/{id}` | altera nome, senha e/ou perfil | 200 |
| DELETE | `/usuario/{id}` | exclui usuário | 204 |
| GET | `/projeto?ano=&semestre=&page=&size=&sort=` | lista projetos (paginado) | 200 |
| GET | `/projeto/{id}` | detalhe com integrantes e média | 200 |
| POST | `/projeto` | cadastra projeto | 201 |
| PUT | `/projeto/{id}` | atualiza projeto | 200 |
| DELETE | `/projeto/{id}` | exclui projeto | 204 |
| GET | `/projeto/{id}/alunos` | integrantes do projeto | 200 |
| GET | `/projeto/{id}/avaliacoes` | avaliações do projeto | 200 |
| GET | `/projeto/{id}/resultado` | média e situação | 200 |
| GET | `/projeto/ranking?ano=&semestre=` | ranking por média | 200 |
| GET | `/aluno?nome=&page=&size=` | lista alunos (paginado, busca por nome) | 200 |
| GET | `/aluno/{id}` | busca por id | 200 |
| GET | `/aluno/uuid/{uuid}` | busca por uuid | 200 |
| POST | `/aluno` | cadastra aluno | 201 |
| PUT | `/aluno/{id}` | atualiza aluno | 200 |
| DELETE | `/aluno/{id}` | exclui aluno | 204 |
| PUT | `/aluno/{id}/projeto` | vincula/transfere o aluno para um projeto | 200 |
| DELETE | `/aluno/{id}/projeto` | remove o aluno do projeto | 200 |
| POST | `/avaliacao` | avalia um projeto | 201 |
| GET | `/avaliacao?page=&size=` | lista avaliações (paginado) | 200 |
| GET | `/avaliacao/{id}` | busca avaliação | 200 |
| PUT | `/avaliacao/{id}` | corrige as notas | 200 |
| DELETE | `/avaliacao/{id}` | exclui avaliação | 204 |

### Formato de erro (igual para todos os erros)

```json
{
  "timestamp": "2026-12-01T10:15:30",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Dados inválidos",
  "caminho": "/avaliador-de-projetos/projeto",
  "campos": [
    { "campo": "semestre", "mensagem": "Semestre deve ser 1 ou 2" }
  ]
}
```

| Status | Quando |
|---|---|
| 400 | validação (`@Valid`), JSON mal formado, id/uuid/ordenação inválidos |
| 401 | sem token, token inválido/expirado, login com senha errada |
| 403 | perfil sem permissão, ou alterar avaliação de outro avaliador |
| 404 | recurso não existe |
| 409 | dado duplicado ou vínculo que impede a operação |
| 422 | regra de negócio (projeto sem alunos, projeto lotado...) |

---

## Como rodar

### Opção 1 — Docker (recomendado)

Com o Docker Desktop aberto ("Engine running"), na pasta do projeto:

```bash
docker compose up -d --build
docker compose logs -f api      # espere "Started AvaliadorDeProjetosApplication"
```

- API: `http://127.0.0.1:8081/avaliador-de-projetos/swagger-ui.html`
- Banco (DBeaver/pgAdmin): `localhost:5433`, banco `avaliador_projetos`, usuário `app`, senha `app123`

| Comando | O que faz |
|---|---|
| `docker compose up -d --build` | sobe tudo (reconstrói a API após mudar o código) |
| `docker compose stop` | para sem apagar nada |
| `docker compose down -v` | remove containers **e o banco** (volta ao estado inicial) |

### Opção 2 — IntelliJ

1. Crie o banco no PostgreSQL local: `CREATE DATABASE avaliador_projetos;`
2. Em `application.properties`, troque `SUA_SENHA_AQUI` pela senha do seu PostgreSQL.
3. Rode `AvaliadorDeProjetosApplication`. O Flyway cria as tabelas e os dados de exemplo.

> Não rode pela IDE e pelo Docker ao mesmo tempo: os dois usam a porta 8081.

### Testes unitários

```bash
mvn test
```

---

## Testando com o Postman

1. **Import** → `postman/Avaliador-de-Projetos.postman_collection.json`.
2. A variável `baseUrl` já aponta para `http://127.0.0.1:8081/avaliador-de-projetos`.
3. Clique na coleção → **Run** → **Run Avaliador de Projetos**.

São **65 requisições em 6 pastas**, todas com testes automáticos (status esperado, corpo de erro, nota final calculada, ordenação do ranking...). Os logins salvam os tokens sozinhos, e os dados criados usam um sufixo único, então a coleção pode ser executada várias vezes. A última pasta apaga o que foi criado.

| Pasta | O que demonstra |
|---|---|
| 1. Autenticação | login dos 3 perfis, senha errada (401), sem token (401), token inválido (401) |
| 2. Usuários | CRUD de usuários, login duplicado (409), perfil inválido (400), aluno sem permissão (403) |
| 3. Projetos | CRUD, paginação, filtros, validação (400), duplicado (409), 403, 404 |
| 4. Alunos | CRUD, busca por nome e uuid, vínculo com projeto, regras 409/422 |
| 5. Avaliações | nota final, 409, 422, 403 de outro professor, resultado e ranking |
| 6. Exclusões | regras de exclusão (409/422) e limpeza dos dados (204) |
#   a v a l i a d o r - d e - p r o j e t o s - f i n a l  
 