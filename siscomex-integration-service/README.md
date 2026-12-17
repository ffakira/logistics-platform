# Siscomex Integration Service

O Siscomex Integration Service é responsável pela integração entre a Logistics Platform e o Portal Único Siscomex.

O serviço mantém os dados das declarações aduaneiras sob sua responsabilidade, disponibiliza operações relacionadas à DUIMP e recebe notificações enviadas pelo Siscomex por meio de webhooks.

Ele também fornece uma API HTTP interna para que outros serviços da plataforma consultem informações aduaneiras sem acessar diretamente seu banco de dados.

## Responsabilidades

- Registrar e consultar declarações aduaneiras.
- Disponibilizar operações de consulta de DUIMP.
- Consultar modelos de DUIMP e informações relacionadas.
- Solicitar e consultar diagnósticos de declarações.
- Integrar-se à API do Portal Único Siscomex.
- Receber e validar notificações enviadas pelo Siscomex.
- Validar a autenticidade das requisições de webhook por meio de um segredo compartilhado.
- Evitar registros duplicados de notificações.
- Persistir os dados aduaneiros no PostgreSQL.
- Disponibilizar informações para os demais serviços por meio de endpoints HTTP.

## Arquitetura

O serviço mantém a responsabilidade pelos dados aduaneiros e pela comunicação com o Siscomex.

```text
                  Portal Único Siscomex
                     |             ^
                     |             |
                  Webhook       API HTTP
                     |             |
                     v             |
             +---------------------------+
             |  Siscomex Integration     |
             |         Service           |
             +---------------------------+
                     |
                     v
                PostgreSQL
                customs schema
                     ^
                     |
             +------------------+
             |                  |
             v                  v
       API Gateway       Import Management
                              Service
```

A comunicação entre os serviços internos ocorre por HTTP.

O Import Management Service consulta as declarações por meio da API do Siscomex Integration Service. Ele não acessa diretamente o schema `customs`.

### Limites de responsabilidade

| Componente | Responsabilidade |
|---|---|
| Siscomex Integration Service | Operações aduaneiras e integração com o Siscomex |
| PostgreSQL | Persistência dos dados pertencentes ao serviço |
| Portal Único Siscomex | Sistema externo de integração aduaneira |
| Import Management Service | Gerenciamento de remessas e associação com declarações |
| API Gateway | Ponto de entrada HTTP da plataforma |
| Eureka | Registro e descoberta de serviços |
| Config Server | Configuração centralizada |

O serviço é a fonte interna de referência para os registros de declarações aduaneiras. Outros microsserviços devem utilizar sua API para consultar esses dados.

## Stack tecnológica

| Tecnologia | Finalidade |
|---|---|
| Java 25 | Runtime da aplicação |
| Spring Boot 4.2.0 | Framework da aplicação |
| Spring Web | API REST |
| Spring Security | Segurança da API |
| Spring OAuth2 Resource Server | Validação de tokens JWT |
| Spring Data JPA | Persistência |
| PostgreSQL 18 | Banco de dados relacional |
| Flyway | Migrações do banco de dados |
| Spring Cloud Config | Configuração centralizada |
| Netflix Eureka | Descoberta de serviços |
| Spring Boot Actuator | Health checks e informações da aplicação |
| Maven | Build e gerenciamento de dependências |
| Docker Compose | Ambiente de desenvolvimento local |

## API

URL base local:

```text
http://localhost:8082
```

### Registrar uma declaração aduaneira

```http
POST /api/customs-declarations
Content-Type: application/json
```

Registra uma declaração aduaneira na plataforma.

Exemplo:

```bash
curl -i -X POST \
  http://localhost:8082/api/customs-declarations \
  -H "Content-Type: application/json" \
  -d '{
    "type": "DUIMP",
    "declarationNumber": "26BR00000000001"
  }'
```

Uma operação bem-sucedida retorna `201 Created`.

### Consultar uma declaração registrada

```http
GET /api/customs-declarations/{id}
```

Consulta uma declaração pelo UUID interno da plataforma.

Exemplo:

```bash
curl -i \
  http://localhost:8082/api/customs-declarations/00000000-0000-0000-0000-000000000000
```

Exemplo de resposta:

```json
{
  "id": "00000000-0000-0000-0000-000000000000",
  "type": "DUIMP",
  "declarationNumber": "26BR00000000001",
  "status": "REGISTERED",
  "createdAt": "2026-12-11T21:12:52.125528Z",
  "updatedAt": "2026-12-11T21:12:52.125528Z"
}
```

Os identificadores e timestamps são ilustrativos.

Esta operação consulta os dados persistidos localmente. Ela não realiza uma nova consulta ao Portal Único Siscomex.

### Consultar uma declaração no Siscomex

```http
GET /api/customs-declarations/{id}/consult?version={version}
```

Consulta uma declaração por meio da integração externa.

Exemplo:

```bash
curl -i \
  "http://localhost:8082/api/customs-declarations/00000000-0000-0000-0000-000000000000/consult?version=1"
```

Esta operação é diferente da consulta local:

- A consulta local recupera os dados registrados na plataforma.
- A consulta externa comunica-se com o Siscomex para obter informações da declaração.

O resultado depende da disponibilidade da API externa, das credenciais, das permissões e da disponibilidade da declaração no ambiente utilizado.

## Operações DUIMP

O serviço disponibiliza endpoints para consulta de modelos e diagnósticos relacionados à DUIMP.

| Método | Endpoint | Finalidade |
|---|---|---|
| GET | `/api/customs-declarations/siscomex/model` | Consultar modelo de DUIMP |
| GET | `/api/customs-declarations/siscomex/model/items` | Consultar modelo de itens da DUIMP |
| GET | `/api/customs-declarations/siscomex/model/registration` | Consultar modelo de registro da DUIMP |
| POST | `/api/customs-declarations/siscomex/{number}/{version}/diagnostics` | Solicitar diagnósticos da DUIMP |
| GET | `/api/customs-declarations/siscomex/{number}/{version}/diagnostics` | Consultar diagnósticos da DUIMP |

Os endpoints de modelo utilizam os parâmetros `number` e `version`.

Exemplo:

```bash
curl -i \
  "http://localhost:8082/api/customs-declarations/siscomex/model?number=26BR00000000001&version=1"
```

A disponibilidade dessas operações depende dos recursos oferecidos pela API Siscomex e da configuração da integração.

## Integração com webhooks Siscomex

O serviço disponibiliza um endpoint HTTP para receber notificações enviadas pelo Siscomex relacionadas à situação de DUIMP.

Endpoint:

```http
POST /api/webhooks/siscomex/duimp
```

### Headers

| Header | Finalidade |
|---|---|
| `event-type` | Identifica o tipo de notificação |
| `secret` | Permite validar o segredo compartilhado |
| `Content-Type` | Identifica o formato do payload |

Tipo de evento atualmente suportado:

```text
dimp-situacao-import
```

O segredo é configurado por meio da variável:

```text
SISCOMEX_WEBHOOK_SECRET
```

### Validação da requisição

O endpoint valida:

- Se o segredo do webhook está configurado.
- Se o segredo recebido corresponde ao segredo configurado.
- Se a comparação do segredo utiliza tempo constante.
- Se o tipo de evento é suportado.
- Se o corpo da requisição contém JSON válido.
- Se a estrutura raiz do payload é válida.

### Respostas HTTP

| Status | Comportamento |
|---|---|
| `202 Accepted` | Notificação aceita |
| `401 Unauthorized` | Segredo ausente ou inválido |
| `400 Bad Request` | Tipo de evento não suportado ou payload inválido |
| `503 Service Unavailable` | Segredo do webhook não configurado |

O endpoint diferencia notificações novas de notificações duplicadas:

```text
QUEUED
DUPLICATE
```

Uma notificação duplicada é reconhecida sem criar um segundo registro para o mesmo evento.

A resposta `202 Accepted` representa a aceitação da notificação pelo endpoint. Ela não deve ser interpretada como confirmação de que todas as alterações de negócio relacionadas já foram concluídas.

## Persistência

O serviço utiliza PostgreSQL e é responsável pelo schema:

```text
customs
```

As alterações de estrutura são gerenciadas pelo Flyway.

Localização das migrações:

```text
src/main/resources/db/migration/
```

### Responsabilidades de persistência

| Dados | Finalidade |
|---|---|
| Declarações aduaneiras | Registros locais das declarações |
| Notificações de webhook | Persistência das notificações recebidas e informações necessárias para seu controle |

O banco de dados pertence ao Siscomex Integration Service. Outros serviços não devem consultar ou modificar diretamente suas tabelas.

### Diretrizes para migrações

- Não altere migrações que já foram aplicadas em ambientes compartilhados.
- Crie uma nova migração para cada alteração de schema.
- Mantenha a propriedade dos dados dentro do serviço.
- Utilize constraints para preservar a integridade dos dados.
- Não exponha entidades JPA diretamente nas respostas HTTP.

O Hibernate utiliza `ddl-auto=validate`. A evolução do schema é responsabilidade do Flyway.

## Integração com Import Management Service

O Import Management Service utiliza o Siscomex Integration Service para consultar declarações aduaneiras antes de associá-las a uma remessa.

Endpoint interno:

```http
GET /api/customs-declarations/{id}
```

Fluxo de associação:

1. Um cliente solicita a associação de uma declaração a uma remessa.
2. O Import Management Service verifica se a remessa existe.
3. O Import Management Service consulta a declaração por HTTP.
4. O Siscomex Integration Service retorna os dados da declaração registrada.
5. O Import Management Service persiste a associação em seu próprio banco de dados.

Cada serviço mantém sua própria responsabilidade:

- Siscomex Integration Service mantém os registros das declarações.
- Import Management Service mantém as remessas e as associações entre remessas e declarações.

Não existe uma chave estrangeira entre os bancos de dados dos serviços.

## Configuração

A configuração é gerenciada pelo Spring Cloud Config.

Arquivo centralizado:

```text
config-repo/siscomex-integration-service.properties
```

### Principais propriedades

| Propriedade | Configuração |
|---|---|
| Porta HTTP | `8082` |
| URL do Eureka | `EUREKA_URL` |
| URL do PostgreSQL | `DATABASE_URL` |
| Usuário do PostgreSQL | `DATABASE_USERNAME` |
| Senha do PostgreSQL | `DATABASE_PASSWORD` |
| URL base do Siscomex | `SISCOMEX_BASE_URL` |
| Identificador do cliente Siscomex | `SISCOMEX_CLIENT_ID` |
| Segredo do cliente Siscomex | `SISCOMEX_CLIENT_SECRET` |
| Segredo do webhook | `SISCOMEX_WEBHOOK_SECRET` |
| Emissor JWT | `KEYCLOAK_ISSUER_URI` |
| URI do conjunto de chaves JWK | `KEYCLOAK_JWK_SET_URI` |

A URL padrão do ambiente de validação é:

```text
https://val.portalunico.siscomex.gov.br
```

O schema utilizado pelo Hibernate e pelo Flyway é:

```text
customs
```

### Variáveis de ambiente

As configurações podem ser sobrescritas pelo ambiente de execução.

Exemplo:

```properties
siscomex.base-url=${SISCOMEX_BASE_URL:https://val.portalunico.siscomex.gov.br}
siscomex.client-id=${SISCOMEX_CLIENT_ID:}
siscomex.client-secret=${SISCOMEX_CLIENT_SECRET:}
siscomex.webhook.secret=${SISCOMEX_WEBHOOK_SECRET:}
```

As credenciais e os segredos devem ser fornecidos externamente.

Nunca versione:

- Credenciais do Siscomex.
- Chaves privadas ou certificados.
- Tokens de autenticação.
- Segredos de webhook.
- Credenciais de produção do banco de dados.

## Executando localmente

O ambiente recomendado para desenvolvimento é o Docker Compose da plataforma.

A partir da raiz do repositório:

```bash
docker compose up -d --build siscomex-integration-service
```

Verifique o container:

```bash
docker compose ps siscomex-integration-service
```

Consulte os logs:

```bash
docker compose logs -f siscomex-integration-service
```

O serviço fica disponível localmente em:

```text
http://localhost:8082
```

As dependências de infraestrutura necessárias incluem PostgreSQL, Config Server, Eureka e Keycloak, conforme a configuração do ambiente local.

### Build com Maven

A partir da raiz do repositório:

```bash
./mvnw -f siscomex-integration-service/pom.xml clean package
```

Para compilar sem executar os testes:

```bash
./mvnw -f siscomex-integration-service/pom.xml clean package -DskipTests
```

## Health Check

O Spring Boot Actuator disponibiliza os endpoints de saúde e informações da aplicação.

Health check:

```http
GET /actuator/health
```

URL local:

```text
http://localhost:8082/actuator/health
```

Os endpoints expostos pela configuração atual são:

```text
/actuator/health
/actuator/info
```

## Testes

Execute a suíte de testes do serviço:

```bash
./mvnw -f siscomex-integration-service/pom.xml test
```

Os testes devem cobrir as regras de negócio e os limites de integração do serviço, incluindo:

- Registro e consulta de declarações.
- Comportamento da integração com o Siscomex.
- Validação das notificações recebidas.
- Rejeição de segredos inválidos.
- Tratamento de tipos de evento não suportados.
- Validação de payloads.
- Proteção contra notificações duplicadas.
- Persistência e integridade dos dados.

Os testes de integração devem utilizar um banco PostgreSQL compatível com o ambiente real, quando necessário.

## Escopo atual

Capacidades documentadas:

- [x] Registro de declarações aduaneiras.
- [x] Consulta local de declarações.
- [x] Integração para consulta de DUIMP.
- [x] Consulta de modelos de DUIMP.
- [x] Operações de diagnóstico de DUIMP.
- [x] Endpoint de webhook Siscomex.
- [x] Validação do segredo do webhook.
- [x] Validação do tipo de evento e do payload.
- [x] Proteção contra notificações duplicadas.
- [x] Persistência no PostgreSQL.
- [x] Migrações com Flyway.
- [x] Integração com Eureka.
- [x] Integração com Spring Cloud Config.
- [x] Validação JWT com Keycloak.

Trabalhos que ainda precisam ser avaliados ou concluídos:

- [ ] Completar o gerenciamento do ciclo de vida das credenciais Siscomex.
- [ ] Completar o gerenciamento de autenticação e tokens.
- [ ] Validar os requisitos de autenticação de webhooks conforme a especificação oficial de integração.
- [ ] Ampliar a validação no ambiente externo de homologação.
- [ ] Expandir métricas operacionais e observabilidade.
- [ ] Verificar cenários adicionais de falha e recuperação.
- [ ] Definir e documentar formalmente as regras de processamento das notificações e atualização do estado das declarações.

O fluxo de notificações deve evoluir de acordo com o entendimento das regras de negócio e do ciclo de vida da DUIMP. Não se deve introduzir infraestrutura de mensageria ou processamento distribuído antes de haver uma necessidade de negócio e operacional claramente definida.

## Documentação relacionada

- [Logistics Platform](../README.md)
- [Import Management Service](../import-management-service/README.md)
- [API Gateway](../api-gateway/README.md)
- [Config Server](../config-server/README.md)
- [Config Repository](../config-repo/README.md)
- [Roadmap de Integrações](../docs/roadmap/integrations.md)
- [Portal Único Siscomex](https://portalunico.siscomex.gov.br/)
- [Ambiente de Validação Siscomex](https://val.portalunico.siscomex.gov.br/portal/)
- [Documentação das APIs Siscomex](https://docs.portalunico.siscomex.gov.br/)
