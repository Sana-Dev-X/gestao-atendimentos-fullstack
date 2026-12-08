# Clara Gestão — Gestão de Atendimentos

> **Projeto demonstrativo de portfólio, com dados inteiramente fictícios.** Não representa um sistema contratado ou utilizado por um cliente real.

Aplicação full stack para organizar clientes, profissionais, agenda e indicadores de uma pequena operação de atendimentos. O projeto demonstra modelagem de domínio, regras de negócio, autenticação, persistência, migrações, interface responsiva e testes.

## Funcionalidades

- Dashboard com clientes, profissionais ativos, atendimentos e receita concluída.
- Cadastro e edição de clientes com validação de e-mail único.
- Cadastro de profissionais e edição pelo card, incluindo nome, especialidade e ativação/inativação.
- Agendamento com validação de conflito de horário e bloqueio de datas passadas.
- Conclusão e cancelamento de atendimentos.
- Tratamento de erros com `ProblemDetail`.
- Dados fictícios criados automaticamente na primeira execução.
- Layout responsivo para desktop e dispositivos móveis.

## Stack

**Backend:** Java 21, Spring Boot 3.5, Spring Data JPA, Spring Security, Bean Validation, PostgreSQL, Flyway, JUnit e MockMvc.

**Frontend:** Angular 20, TypeScript, SCSS, HttpClient, Jasmine e Karma.

**Infraestrutura:** Docker Compose, PostgreSQL 17 e Nginx.

## Arquitetura

```mermaid
flowchart LR
    U[Usuário] --> W[Angular + Nginx]
    W -->|HTTP Basic / JSON| A[Spring Boot API]
    A --> S[Serviços e regras de negócio]
    S --> R[Spring Data JPA]
    R --> P[(PostgreSQL)]
    A --> M[Flyway migrations]
    M --> P
```

## Executar com Docker

Pré-requisitos: Docker e Docker Compose.

O PostgreSQL usa a porta local `5433` por padrão para evitar conflito com outro banco que já esteja usando `5432`. Para alterá-la, defina `POSTGRES_PORT` no arquivo `.env`.

```bash
docker compose up --build
```

Acesse `http://localhost:4200`.

**Credenciais exclusivas da demonstração local:** `admin` / `admin123`.

Para personalizar o ambiente, copie `.env.example` para `.env` e substitua as senhas **antes da primeira inicialização**. O PostgreSQL preserva a senha original no volume; alterar `POSTGRES_PASSWORD` depois não atualiza essa senha automaticamente. Para recriar exclusivamente os dados fictícios com novas senhas, use `docker compose down -v` e depois `docker compose up --build`. Atenção: o comando `down -v` apaga os dados deste projeto.

## Executar em desenvolvimento

### 1. Banco de dados

```bash
docker compose up -d postgres
```

### 2. Backend

```bash
cd backend
# Git Bash
./mvnw.cmd spring-boot:run
# Windows PowerShell
.\mvnw.cmd spring-boot:run
# Linux/macOS
sh mvnw spring-boot:run
```

A API ficará em `http://localhost:8080`.

### 3. Frontend

```bash
cd frontend
npm ci
npm run dev
```

O proxy de desenvolvimento encaminha `/api` para o backend.

## Testes e build

```bash
# Backend
cd backend
mvnw.cmd test

# Frontend
cd frontend
npm ci
npm run build
npm test
```

Se o Chrome não estiver no caminho padrão, defina `CHROME_BIN` para um navegador compatível, como Edge ou Chromium.

## Principais endpoints

| Método | Endpoint | Finalidade |
|---|---|---|
| GET | `/api/dashboard` | Indicadores consolidados |
| GET/POST | `/api/clientes` | Listar e cadastrar clientes |
| PUT/DELETE | `/api/clientes/{id}` | Atualizar e excluir clientes |
| GET/POST | `/api/profissionais` | Listar e cadastrar profissionais |
| PUT | `/api/profissionais/{id}` | Atualizar nome, especialidade e status |
| PATCH | `/api/profissionais/{id}/status` | Ativar ou inativar profissional |
| GET/POST | `/api/atendimentos` | Listar e agendar atendimentos |
| PATCH | `/api/atendimentos/{id}/status` | Concluir ou cancelar atendimento |

Todos os endpoints exigem autenticação.

## Estrutura

```text
backend/
  src/main/java/.../config       # Segurança e dados fictícios
  src/main/java/.../domain       # Entidades e enum
  src/main/java/.../repository   # Persistência
  src/main/java/.../service      # Regras de negócio
  src/main/java/.../web          # Controllers, DTOs e erros
  src/main/resources/db/migration
  src/test                       # Testes de integração
frontend/
  src/app                        # Interface, serviços e autenticação
```

## Limites da demonstração

- HTTP Basic foi escolhido para simplificar a execução local. Em produção, use HTTPS, gestão segura de segredos e uma estratégia de autenticação adequada ao contexto.
- Não há agendamento recorrente, notificações, controle de permissões por profissional ou integração com calendário externo.
- Os relatórios são indicadores resumidos; geração avançada de PDF é demonstrada em outro projeto do portfólio.

## Autor

Desenvolvido por [Deiverson Amorim](https://github.com/Sana-Dev-X) como demonstração técnica de Java, Spring Boot, Angular e PostgreSQL.
