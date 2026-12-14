# Simulado 5 — Help Desk (Técnicos e Chamados)

API REST para cadastrar técnicos de suporte e controlar o ciclo de vida dos chamados: abertura, atribuição, resolução e cancelamento.

**Java 17+ · Spring Boot 3 · Spring Data JPA · Spring Security (HTTP Basic) · Flyway · PostgreSQL**

> 📄 O enunciado completo está em **[ENUNCIADO.md](ENUNCIADO.md)**. Tente resolver sozinho primeiro e use este código para conferir.

---

## O que este simulado treina (diferenças em relação à base)

| Conceito novo | Onde ver |
|---|---|
| **Relacionamento OPCIONAL** (FK que aceita `NULL`, `optional = true`) | `V2__...sql`, `Chamado.tecnico` |
| **`LEFT JOIN`** para não "sumir" com os chamados sem técnico no filtro | `ChamadoRepository.filtrar` |
| **DTO resumido null-safe** (`"tecnico": null` sem `NullPointerException`) | `TecnicoResumoDTO.fromEntity` |
| **Máquina de estados** com 4 status e transições permitidas | `StatusChamado`, `ChamadoService` |
| **PATCH com corpo** (`{ "tecnicoId": 1 }`, `{ "solucao": "..." }`) | `AtribuicaoRequestDTO`, `ResolucaoRequestDTO`, `ChamadoController` |
| **Datas preenchidas em etapas** (abertura, início do atendimento, resolução) | `ChamadoService.abrir` / `atribuir` / `resolver` |
| **Limite contado no banco** (máx. 3 chamados em atendimento por técnico) | `ChamadoRepository.countByTecnicoIdAndStatus` |
| **Mesmo enum em duas entidades** e comparação de área com `!=` | `Area`, `ChamadoService.atribuir` |
| **Regra ao inativar** (não inativar quem tem chamado em atendimento) | `TecnicoService.atualizar` |
| `existsByEmailIgnoreCase` (único sem diferenciar maiúsculas) | `TecnicoRepository` |
| Método auxiliar `exigirStatus` para não repetir o `if` de status | `ChamadoService` |

**Tradução da base:** `Item` → `Tecnico` · `Solicitacao` → `Chamado` · `codigo` → `email` · `capacidade` → *limite de 3 chamados* · `ATIVA` → `ABERTO` / `EM_ATENDIMENTO` · `CONCLUIDA` → `RESOLVIDO` · `/conclusao` → `/resolucao`

---

## Resolução: rotas, métodos e códigos

| # | Operação | Método | Rota | Sucesso | Erros possíveis |
|---|---|---|---|---|---|
| 1 | Status | `GET` | `/status` | 200 | — |
| 2 | Cadastrar técnico | `POST` | `/tecnicos` | 201 | 400, 409 (e-mail) |
| 3 | Listar técnicos | `GET` | `/tecnicos?area=` | 200 | 400 |
| 4 | Buscar técnico | `GET` | `/tecnicos/{id}` | 200 | 404 |
| 5 | Atualizar técnico | `PUT` | `/tecnicos/{id}` | 200 | 400, 404, 409, 422 |
| 6 | Abrir chamado | `POST` | `/chamados` | 201 | 400 |
| 7 | Listar chamados | `GET` | `/chamados?status=&prioridade=&tecnicoId=` | 200 | 400 |
| 8 | Buscar chamado | `GET` | `/chamados/{id}` | 200 | 404 |
| 9 | Atualizar chamado | `PUT` | `/chamados/{id}` | 200 | 400, 404, 409 |
| 10 | Atribuir técnico | `PATCH` | `/chamados/{id}/atribuicao` | 200 | 400, 404, 409, 422 |
| 11 | Resolver | `PATCH` | `/chamados/{id}/resolucao` | 200 | 400, 404, 409 |
| 12 | Cancelar | `PATCH` | `/chamados/{id}/cancelamento` | 200 | 404, 409 |

**Por que a atribuição não vai no `PUT` do chamado?** Porque ela é uma **ação** com regras próprias (área, limite, técnico ativo) e muda o status. Uma rota separada deixa isso claro, e o `PUT` continua sendo só a edição dos dados do chamado.

---

## Regras de negócio → código → HTTP

| Regra do enunciado | Onde | HTTP |
|---|---|---|
| E-mail do técnico único | `TecnicoService` → `existsByEmailIgnoreCase` / `...AndIdNot` | 409 |
| Não inativar técnico com chamados em atendimento | `TecnicoService.atualizar` | 422 |
| Abertura: `ABERTO`, data de abertura, sem técnico | `ChamadoService.abrir` | — |
| `PUT` só em `ABERTO` | `ChamadoService.atualizar` → `exigirStatus` | 409 |
| Atribuir só `ABERTO` | `ChamadoService.atribuir` → `exigirStatus` | 409 |
| Técnico existe / ativo | `TecnicoService.buscarEntidadePorId` / `ChamadoService.atribuir` | 404 / 422 |
| Área do técnico = área do chamado | `ChamadoService.atribuir` | 422 |
| Máximo de 3 chamados em atendimento | `ChamadoService.atribuir` + `countByTecnicoIdAndStatus` | 422 |
| Resolver só `EM_ATENDIMENTO`, com solução | `ChamadoService.resolver` / `ResolucaoRequestDTO` | 409 / 400 |
| Cancelar só `ABERTO` | `ChamadoService.cancelar` | 409 |

### O molde de toda ação de status

```java
Chamado chamado = buscarEntidadePorId(id);                   // 1. existe?          -> 404
exigirStatus(chamado, StatusChamado.ABERTO, "atribuídos");    // 2. status permite?  -> 409
if (...regra...) throw new RegraNegocioException("...");      // 3. outras regras    -> 422
chamado.setStatus(...); chamado.setData...(agora());          // 4. muda e salva
return ChamadoResponseDTO.fromEntity(chamadoRepository.save(chamado));
```

Com esse molde, atribuir, resolver e cancelar ficam quase iguais. Na prova, escreva um e copie para os outros.

### A pegadinha do relacionamento opcional

```sql
-- ERRADO: c.tecnico.id no WHERE vira INNER JOIN -> chamados sem técnico somem
SELECT c FROM Chamado c WHERE (:tecnicoId IS NULL OR c.tecnico.id = :tecnicoId)

-- CERTO: LEFT JOIN mantém os chamados sem técnico
SELECT c FROM Chamado c LEFT JOIN c.tecnico t WHERE (:tecnicoId IS NULL OR t.id = :tecnicoId)
```

O script de testes confere isso ("Chamados sem técnico aparecem").

---

## Estrutura

```
src/main/java/br/com/senai/helpdesk/
├── HelpdeskApiApplication.java        [FIXO]
├── config/SecurityConfig.java         [FIXO]
├── controller/  StatusController [FIXO] · TecnicoController · ChamadoController
├── dto/         Tecnico{Request,Response,Resumo} · Chamado{Request,Response}
│                Atribuicao/Resolucao RequestDTO · Erro/Status [FIXO]
├── entity/      Tecnico · Chamado · Area · Prioridade · StatusChamado
├── exception/   [FIXO]
├── repository/  TecnicoRepository · ChamadoRepository
└── service/     TecnicoService · ChamadoService
src/main/resources/db/migration/
├── V1__criar_tabela_tecnicos.sql
└── V2__criar_tabela_chamados.sql
```

---

## Como rodar no VS Code

### 1. Uma vez por computador
- **JDK 17 ou 21**, **PostgreSQL** (com pgAdmin) e **Git** instalados.
- No VS Code, aba **Extensions** (`Ctrl+Shift+X`), instale:
  - **Extension Pack for Java** (Microsoft): obrigatória;
  - **Spring Boot Extension Pack** (VMware/Broadcom): recomendada;
  - **REST Client** (Huachao Mao): para usar o `requisicoes.http`.

### 2. Abrir o projeto
**File → Open Folder...** e escolha a pasta **onde está o `pom.xml`**. Ele precisa aparecer direto na raiz do Explorer (`Ctrl+Shift+E`), sem nenhuma pasta antes. Espere a barra azul de baixo mostrar **`Java: Ready`**; na primeira vez o Maven baixa as dependências e precisa de internet.

### 3. Criar o banco VAZIO
No pgAdmin: **Databases → Create → Database...** → nome `helpdesk` → **Save**. Ou no Query Tool:

```sql
CREATE DATABASE helpdesk;
```

**Não crie tabelas:** o Flyway cria tudo ao iniciar a aplicação.

> Se a senha do seu PostgreSQL não for `postgres`, troque o valor depois dos `:` em `spring.datasource.password` no `src/main/resources/application.properties`.

### 4. Rodar
Abra `src/main/java/br/com/senai/helpdesk/HelpdeskApiApplication.java` e clique em **`Run`**, que aparece logo acima do `public static void main` (ou aperte `F5`). No console devem aparecer:

```
Migrating schema "public" to version "1 - ..."
Migrating schema "public" to version "2 - ..."
Successfully applied 2 migrations ...
Tomcat started on port 8080 (http)
```

Teste no navegador: <http://localhost:8080/status> → `{"status":"online"}`

Para **parar**: quadrado vermelho ⏹ no alto da tela (ou `Shift+F5`). Pare sempre antes de rodar de novo; senão aparece *"Port 8080 was already in use"*.

### 5. Testar
- **`requisicoes.http`**: clique em **`Send Request`** acima de cada requisição. Usuário e senha já estão no arquivo (`avaliador` / `senai123`).
- **Teste automático**: com o banco vazio e a aplicação rodando, abra um terminal **Git Bash** (setinha ao lado do **+** no painel de terminal) e rode:

```bash
bash scripts/testar-api.sh
```

- **Zerar o banco** para treinar de novo: pare a aplicação e, no pgAdmin, conectado no banco `postgres`, rode:

```sql
DROP DATABASE helpdesk;
```

```sql
CREATE DATABASE helpdesk;
```

### Problemas comuns
| Problema | Solução |
|---|---|
| Não aparece `Run \| Debug` acima do `main` | espere `Java: Ready`; confira a extensão **Extension Pack for Java** |
| Tudo sublinhado de vermelho | `Ctrl+Shift+P` → **Java: Clean Java Language Server Workspace** → **Restart and delete** |
| `database "helpdesk" does not exist` | crie o banco (passo 3) |
| `password authentication failed` | ajuste a senha no `application.properties` |
| `Connection refused` (5432) | PostgreSQL desligado: Windows → **Serviços** → `postgresql-x64-...` → **Iniciar** |
| `Migration checksum mismatch` | uma migration foi editada depois de rodar: apague e recrie o banco |
| `Schema-validation: missing table/column` | nome diferente entre a entidade (`@Table`/`@Column`) e a migration |
| `Unsupported Database: PostgreSQL` | falta `flyway-database-postgresql` no `pom.xml` |
| POST/PUT/PATCH retornam 403 | falta `.csrf(csrf -> csrf.disable())` no `SecurityConfig` |
