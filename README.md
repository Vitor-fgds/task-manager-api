# task-manager-api

API REST para gerenciamento de tarefas, com autenticação e autorização por usuário via JWT.

Este repositório é o **backend** do projeto *task-manager*. Ele foi construído para ser consumido por um **frontend separado** (task-manager frontend) — não é uma API pública de propósito geral, e o CORS é configurado especificamente para liberar a origem desse frontend.

## Tecnologias

- Java 25
- Spring Boot 4.1.0
- Spring Security (autenticação stateless com JWT)
- Spring Data JPA / Hibernate
- PostgreSQL
- Flyway (versionamento do schema do banco)
- Lombok
- Maven

## Pré-requisitos

- JDK 25
- Docker (para subir o PostgreSQL via `docker-compose`)

## Como rodar localmente

1. Suba o banco de dados:

   ```bash
   docker compose up -d
   ```

   Isso cria um container PostgreSQL na porta `5480`.

2. Defina as variáveis de ambiente (veja a tabela abaixo) — pode exportá-las no shell ou usar um arquivo `.env` (já está no `.gitignore`).

3. Rode a aplicação:

   ```bash
   ./mvnw spring-boot:run
   ```

   As migrations do Flyway rodam automaticamente na inicialização. A API sobe em `http://localhost:8080`.

## Variáveis de ambiente

| Variável | Obrigatória | Padrão | Descrição |
|---|---|---|---|
| `JWT_SECRET` | Sim | — | Segredo usado para assinar/validar os tokens JWT (HMAC256). A aplicação não sobe sem essa variável. |
| `DB_USERNAME` | Não | `task_user` | Usuário do PostgreSQL. |
| `DB_PASSWORD` | Não | `task_password` | Senha do PostgreSQL. |
| `CORS_ALLOWED_ORIGINS` | Não | `http://localhost:5173` | Origens do frontend liberadas no CORS, separadas por vírgula (ex: `http://localhost:5173,https://meufrontend.com`). |

> O nome do banco (`task_db`) está fixo na configuração da aplicação — se for alterar o `DB_DATABASE` do `docker-compose.yaml`, mantenha-o igual a `task_db`.

## Autenticação

A API usa JWT no header `Authorization`. Após o login, envie o token em toda requisição a rotas protegidas:

```
Authorization: Bearer <token>
```

O token expira em 2 horas.

## Endpoints

### Autenticação (`/auth`) — públicos

| Método | Rota | Body | Resposta |
|---|---|---|---|
| POST | `/auth/registrar` | `{ "name": "...", "email": "...", "senha": "..." }` | `201 Created` (sem corpo) |
| POST | `/auth/login` | `{ "email": "...", "senha": "..." }` | `200 OK` → `{ "token": "..." }` |

### Tarefas (`/tarefas`) — exigem token

Cada tarefa pertence a um usuário; todas as operações abaixo só enxergam/alteram as tarefas do usuário autenticado (tentar acessar uma tarefa de outra pessoa retorna `404`).

| Método | Rota | Body | Resposta |
|---|---|---|---|
| POST | `/tarefas` | `{ "title": "...", "description": "...", "dueDate": "AAAA-MM-DD" }` | `201 Created` → tarefa criada |
| GET | `/tarefas` | — | `200 OK` → lista de tarefas do usuário |
| PUT | `/tarefas/{id}` | `{ "title": "...", "description": "...", "dueDate": "AAAA-MM-DD" }` | `200 OK` → tarefa atualizada |
| PATCH | `/tarefas/{id}/concluir` | — | `200 OK` → tarefa marcada como concluída |
| DELETE | `/tarefas/{id}` | — | `204 No Content` |

Formato de resposta de uma tarefa:

```json
{
  "id": 1,
  "title": "Estudar Spring",
  "description": "Revisar security",
  "dueDate": "2026-08-10",
  "completed": false,
  "userName": "Vitor"
}
```

### Erros

Erros de negócio seguem o formato [RFC 7807 (Problem Details)](https://www.rfc-editor.org/rfc/rfc7807):

```json
{
  "status": 404,
  "title": "Not Found",
  "detail": "Tarefa não encontrada"
}
```

| Status | Quando acontece |
|---|---|
| `400` | Corpo da requisição inválido (falha de validação) |
| `401` | Credenciais inválidas no login, ou token ausente/inválido em rota protegida |
| `404` | Recurso não encontrado (ou pertence a outro usuário) |
| `409` | E-mail já cadastrado no registro |

## Estrutura do projeto

```
src/main/java/dev/vitor/task_manager/
├── controller/       # Endpoints REST
├── service/
│   ├── auth/         # Autenticação, geração/validação de JWT
│   └── app/          # Regras de negócio das tarefas
├── model/            # Entidades JPA
├── dto/               # Objetos de entrada/saída dos endpoints
├── repository/        # Interfaces Spring Data JPA
├── exception/          # Exceções customizadas + tratamento global
└── infra/security/     # Configuração do Spring Security e CORS

src/main/resources/db/migration/   # Migrations do Flyway
```
