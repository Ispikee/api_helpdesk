# SIMULADO PRÁTICO 5 — DESENVOLVIMENTO DE API REST

**Tempo da prova:** 2 horas e 30 minutos
**Modalidade:** individual
**Tecnologias:** Java, Spring Boot, Spring Data JPA, Spring Security, Flyway e PostgreSQL

## Situação-problema

O setor de TI de uma empresa recebe pedidos de suporte por e-mail e telefone. Sem um registro centralizado, chamados se perdem, técnicos ficam sobrecarregados enquanto outros estão livres e não se sabe quando um problema foi resolvido nem qual foi a solução aplicada.

A empresa necessita de uma API para cadastrar seus técnicos e controlar o ciclo de vida dos chamados.

Um chamado é aberto **sem técnico** e, posteriormente, é atribuído a **um único técnico**. Um técnico poderá atender vários chamados ao longo do tempo.

O acesso às funcionalidades deverá ser protegido por autenticação básica.

## Dados do técnico

Um técnico deverá possuir:

- identificador numérico gerado pela aplicação;
- nome;
- e-mail (único entre os técnicos);
- área de atuação;
- indicação de que o técnico está ativo ou inativo.

A área de atuação deverá aceitar os valores `REDES`, `HARDWARE`, `SOFTWARE` e `SISTEMAS`.

## Dados do chamado

Um chamado deverá possuir:

- identificador numérico gerado pela aplicação;
- título;
- descrição do problema;
- nome do solicitante;
- e-mail do solicitante;
- área do problema (mesmos valores da área do técnico);
- prioridade;
- status;
- data e hora de abertura;
- data e hora de início do atendimento;
- data e hora de resolução;
- solução aplicada;
- técnico responsável (opcional até a atribuição).

A prioridade deverá aceitar os valores `BAIXA`, `MEDIA`, `ALTA` e `CRITICA`.

O status deverá aceitar os valores `ABERTO`, `EM_ATENDIMENTO`, `RESOLVIDO` e `CANCELADO`.

## Ciclo de vida do chamado

```
            atribuição              resolução
ABERTO ─────────────────► EM_ATENDIMENTO ─────────────► RESOLVIDO
   │
   │ cancelamento
   ▼
CANCELADO
```

Nenhuma outra transição é permitida.

## Requisitos gerais

A solução deverá:

- utilizar Java e Spring Boot;
- disponibilizar uma API REST;
- utilizar PostgreSQL, Spring Data JPA e Flyway;
- utilizar Spring Security com autenticação HTTP Basic;
- possuir camadas de controller, service e repository;
- utilizar entidades para os dados persistidos e DTOs para os dados recebidos e retornados;
- implementar o relacionamento entre técnicos e chamados;
- validar os dados obrigatórios e aplicar as regras de negócio;
- tratar adequadamente recursos inexistentes e requisições inválidas;
- utilizar corretamente os recursos do protocolo HTTP.

Não será necessário implementar: JWT, cadastro de usuários, perfis de acesso, documentação OpenAPI, paginação, interface gráfica, exclusão de técnicos ou chamados.

## Inicialização e versionamento do banco

O banco deverá ser criado e evoluído exclusivamente por migrations, funcionando a partir de um banco PostgreSQL vazio, com pelo menos duas migrations versionadas (técnicos; depois chamados e sua associação com os técnicos). A geração automática do Hibernate não poderá ser utilizada.

## Autenticação

```
Usuário: avaliador
Senha: senai123
```

A senha deverá ser codificada adequadamente. A rota de verificação de funcionamento deverá ser pública; todas as demais deverão exigir autenticação.

## Operações da API

A escolha dos métodos HTTP e dos códigos de status faz parte da avaliação.

### 1. Verificar o funcionamento da aplicação

Rota: `/status` — sem autenticação. Resposta: `{ "status": "online" }`

### 2. Cadastrar um técnico

Rota: `/tecnicos`

```json
{
  "nome": "Rafael Torres",
  "email": "rafael.torres@empresa.com",
  "area": "REDES",
  "ativo": true
}
```

Resposta: os mesmos campos acrescidos do `id`.

### 3. Listar os técnicos

Rota: `/tecnicos` — parâmetro opcional de consulta: `area`.

### 4. Buscar um técnico pelo identificador

Rota: `/tecnicos/{id}`

### 5. Atualizar um técnico

Rota: `/tecnicos/{id}` — corpo igual ao do cadastro.

### 6. Abrir um chamado

Rota: `/chamados`

```json
{
  "titulo": "Sem acesso à internet",
  "descricao": "Os computadores do setor financeiro estão sem internet desde as 9h.",
  "solicitante": "Juliana Costa",
  "emailSolicitante": "juliana.costa@empresa.com",
  "area": "REDES",
  "prioridade": "ALTA"
}
```

Resposta esperada:

```json
{
  "id": 1,
  "titulo": "Sem acesso à internet",
  "descricao": "Os computadores do setor financeiro estão sem internet desde as 9h.",
  "solicitante": "Juliana Costa",
  "emailSolicitante": "juliana.costa@empresa.com",
  "area": "REDES",
  "prioridade": "ALTA",
  "status": "ABERTO",
  "dataAbertura": "2027-03-10T09:15:00",
  "dataInicioAtendimento": null,
  "dataResolucao": null,
  "solucao": null,
  "tecnico": null
}
```

### 7. Listar os chamados

Rota: `/chamados` — parâmetros opcionais de consulta (combináveis): `status`, `prioridade`, `tecnicoId`.

Chamados ainda sem técnico deverão aparecer normalmente quando `tecnicoId` não for informado.

### 8. Buscar um chamado pelo identificador

Rota: `/chamados/{id}`

### 9. Atualizar um chamado

Rota: `/chamados/{id}` — corpo igual ao da abertura.

### 10. Atribuir um técnico ao chamado

Rota: `/chamados/{id}/atribuicao`

```json
{
  "tecnicoId": 1
}
```

Resposta: o chamado com status `EM_ATENDIMENTO`, data de início do atendimento preenchida e o técnico resumido:

```json
"tecnico": {
  "id": 1,
  "nome": "Rafael Torres",
  "area": "REDES"
}
```

### 11. Resolver o chamado

Rota: `/chamados/{id}/resolucao`

```json
{
  "solucao": "Switch do 2º andar reiniciado e cabo de uplink substituído."
}
```

### 12. Cancelar o chamado

Rota: `/chamados/{id}/cancelamento` — sem corpo.

## Regras de negócio

**Técnicos:**

- o e-mail deverá ser único (na atualização, desconsiderando o próprio técnico);
- um técnico com chamados `EM_ATENDIMENTO` não poderá ser inativado.

**Abertura:**

- o status inicial deverá ser `ABERTO`;
- a data e hora de abertura deverão ser definidas pela aplicação;
- o chamado é aberto sem técnico; datas de atendimento, resolução e solução começam vazias.

**Atualização:**

- somente chamados `ABERTO` podem ser alterados;
- o status, as datas e o técnico deverão ser preservados.

**Atribuição:**

- somente chamados `ABERTO` podem receber técnico;
- o técnico deverá existir e estar ativo;
- a área do técnico deverá ser a mesma área do chamado;
- um técnico poderá ter no máximo **3 chamados `EM_ATENDIMENTO`** ao mesmo tempo;
- o status passa a `EM_ATENDIMENTO` e a data e hora de início do atendimento deverão ser registradas.

**Resolução:**

- somente chamados `EM_ATENDIMENTO` podem ser resolvidos;
- a solução é obrigatória;
- o status passa a `RESOLVIDO` e a data e hora de resolução deverão ser registradas.

**Cancelamento:**

- somente chamados `ABERTO` podem ser cancelados (um chamado já em atendimento deve ser resolvido).

## Validações obrigatórias

- nome do técnico obrigatório;
- e-mail do técnico obrigatório e em formato válido;
- área obrigatória;
- título obrigatório (máximo 120 caracteres);
- descrição obrigatória (máximo 1000 caracteres);
- nome do solicitante obrigatório;
- e-mail do solicitante obrigatório e em formato válido;
- prioridade obrigatória;
- técnico obrigatório na atribuição;
- solução obrigatória na resolução.

## Tratamento de erros

A aplicação deverá tratar, no mínimo: técnico não encontrado; chamado não encontrado; e-mail duplicado; inativação de técnico com chamados em atendimento; técnico inativo; área incompatível; limite de chamados do técnico; transição de status inválida; valores inválidos de enum; dados obrigatórios não informados; credenciais ausentes ou inválidas.

Situações previstas nos requisitos não deverão resultar em erro interno da aplicação.

## Critérios de avaliação

| Critério | Pontos |
|---|---|
| Arquitetura e separação de responsabilidades | 10 |
| Modelagem das entidades e relacionamento | 15 |
| Migrations e versionamento do banco | 10 |
| Persistência e consultas | 8 |
| Regras de negócio e camada de serviço | 20 |
| API REST e protocolo HTTP | 15 |
| DTOs e validação | 8 |
| Segurança | 10 |
| Qualidade geral e funcionamento | 4 |
| **Total** | **100** |
