# Repositório de Configuração

Repositório de configurações externas dos serviços Spring Boot da Logistics Platform, disponibilizadas por meio do [Spring Cloud Config](https://docs.spring.io/spring-cloud-config/reference/).

Este diretório contém arquivos `.properties` específicos de cada aplicação. O objetivo é manter as configurações fora dos pacotes individuais dos serviços e disponibilizar uma fonte centralizada para os ambientes de desenvolvimento local e Docker Compose.

## Estrutura do repositório

```text
config-repo/
├── api-gateway.properties
├── import-management-service.properties
└── siscomex-integration-service.properties
```

O Spring Cloud Config resolve os arquivos com base no nome da aplicação e no perfil ativo.

Atualmente, o repositório utiliza o perfil `default` e não possui arquivos específicos para outros ambientes.

## Arquivos de configuração

| Arquivo | Aplicação | Responsabilidade |
|---|---|---|
| `api-gateway.properties` | `api-gateway` | Roteamento HTTP, descoberta de serviços, validação JWT e endpoints de gerenciamento |
| `import-management-service.properties` | `import-management-service` | Banco de dados, JPA, Flyway, integração HTTP com o serviço Siscomex e autenticação entre serviços |
| `siscomex-integration-service.properties` | `siscomex-integration-service` | Banco de dados, schema `customs`, Flyway, integração com a API Siscomex e configuração de webhooks |

### API Gateway

O arquivo `api-gateway.properties` define:

- Porta HTTP `8080`.
- Endereço do registro de serviços Eureka.
- Rotas para os serviços internos.
- Exposição dos endpoints de gerenciamento do Gateway.
- Validação de tokens JWT por meio do Keycloak.

Rotas configuradas:

| Rota | Serviço de destino |
|---|---|
| `/api/shipments/**` | `import-management-service` |
| `/api/webhooks/siscomex/**` | `siscomex-integration-service` |
| `/api/customs-declarations/**` | `siscomex-integration-service` |
| `/api/admin/**` | `siscomex-integration-service` |
| `/api/siscomex/catp/**` | `siscomex-integration-service` |

Os destinos utilizam o mecanismo de descoberta de serviços do Spring Cloud Gateway:

```properties
uri=lb://import-management-service
uri=lb://siscomex-integration-service
```

O prefixo `lb://` permite que o Gateway localize as instâncias registradas no Eureka.

### Import Management Service

O arquivo `import-management-service.properties` define:

- Porta HTTP `8081`.
- Endereço do registro de serviços Eureka.
- Conexão com PostgreSQL.
- Validação do schema pelo Hibernate.
- Migrações de banco de dados com Flyway.
- Desativação do JPA Open Session in View.
- Exposição dos endpoints `health` e `info` do Actuator.
- URL do `siscomex-integration-service`.
- Autenticação OAuth2 entre serviços usando o fluxo `client_credentials`.
- Configuração do Keycloak como provedor de autenticação.

A integração com o serviço Siscomex utiliza a seguinte configuração:

```properties
siscomex-integration-service.base-url=${CUSTOM_SERVICES_BASE_URL:http://siscomex-integration-service:8082}
```

O Hibernate utiliza `ddl-auto=validate`. Portanto, as alterações no schema são gerenciadas pelas migrações Flyway, e não pela geração automática de estruturas pelo Hibernate.

### Siscomex Integration Service

O arquivo `siscomex-integration-service.properties` define:

- Porta HTTP `8082`.
- Endereço do registro de serviços Eureka.
- Conexão com PostgreSQL.
- Schema padrão `customs` para o Hibernate.
- Configuração do Flyway para o schema `customs`.
- URL base da API Siscomex.
- Credenciais de integração com o Siscomex.
- Segredo utilizado na validação dos webhooks.
- Validação JWT por meio do Keycloak.
- Exposição dos endpoints `health` e `info` do Actuator.
- Habilitação de virtual threads.

A URL padrão da API Siscomex é:

```text
https://val.portalunico.siscomex.gov.br
```

As credenciais e o segredo do webhook são configurados por variáveis de ambiente.

O serviço utiliza o schema `customs`, mantendo explícita a separação das estruturas de persistência sob sua responsabilidade.

## Config Server

A aplicação `config-server` executa o Spring Cloud Config Server na porta `8888`.

O servidor utiliza o perfil `native`:

```properties
spring.profiles.active=native
spring.cloud.config.server.native.search-locations=file:../config-repo
```

O backend `native` lê os arquivos diretamente do sistema de arquivos, sem utilizar um repositório Git como fonte de configuração.

### Docker Compose

No ambiente Docker Compose, o diretório de configuração é montado no container do Config Server:

```yaml
volumes:
  - ./config-repo:/config-repo:ro
```

Dentro do container, o Config Server utiliza:

```text
file:/config-repo
```

O volume é montado como somente leitura (`ro`), impedindo que o container altere os arquivos de configuração do host.

## Resolução de configurações

O Spring Cloud Config disponibiliza as configurações de cada aplicação por meio do endpoint:

```http
GET /{application}/{profile}
```

Exemplos:

```http
GET http://localhost:8888/api-gateway/default

GET http://localhost:8888/import-management-service/default

GET http://localhost:8888/siscomex-integration-service/default
```

O nome da aplicação corresponde ao nome do arquivo de configuração, sem a extensão `.properties`.

Por exemplo, uma aplicação com:

```properties
spring.application.name=import-management-service
```

recebe as configurações de:

```text
import-management-service.properties
```

## Variáveis de ambiente

Os valores que variam entre ambientes utilizam placeholders do Spring com valores padrão quando aplicável.

Exemplo:

```properties
spring.datasource.url=${DATABASE_URL:jdbc:postgresql://postgres:5432/logistics}
```

Isso permite reutilizar os mesmos arquivos de configuração em diferentes ambientes, substituindo os valores por variáveis de ambiente quando necessário.

Variáveis atualmente utilizadas:

| Variável | Serviços | Finalidade |
|---|---|---|
| `EUREKA_URL` | Gateway, Import Management, Siscomex Integration | URL do registro Eureka |
| `DATABASE_URL` | Import Management, Siscomex Integration | URL JDBC do PostgreSQL |
| `DATABASE_USERNAME` | Import Management, Siscomex Integration | Usuário do banco de dados |
| `DATABASE_PASSWORD` | Import Management, Siscomex Integration | Senha do banco de dados |
| `CUSTOM_SERVICES_BASE_URL` | Import Management | URL base do Siscomex Integration Service |
| `IMPORT_MANAGEMENT_SERVICE_CLIENT_SECRET` | Import Management | Segredo do cliente OAuth2 usado na comunicação entre serviços |
| `KEYCLOAK_ISSUER_URI` | Gateway, Import Management, Siscomex Integration | URI do emissor JWT |
| `KEYCLOAK_JWK_SET_URI` | Gateway, Import Management, Siscomex Integration | URI do conjunto de chaves públicas JWK |
| `SISCOMEX_BASE_URL` | Siscomex Integration | URL base da API Siscomex |
| `SISCOMEX_CLIENT_ID` | Siscomex Integration | Identificador do cliente Siscomex |
| `SISCOMEX_CLIENT_SECRET` | Siscomex Integration | Segredo do cliente Siscomex |
| `SISCOMEX_WEBHOOK_SECRET` | Siscomex Integration | Segredo utilizado na validação dos webhooks |

Credenciais, tokens e outros segredos devem ser fornecidos pelo ambiente de execução. Não devem ser armazenados neste repositório.

No Docker Compose, as variáveis específicas do Siscomex Integration Service são carregadas pelo arquivo:

```text
siscomex-integration-service/.env
```

## Adicionando configuração para um serviço

Para adicionar configuração centralizada a uma nova aplicação:

1. Crie um arquivo `.properties` com o mesmo nome definido em `spring.application.name`.
2. Adicione as propriedades necessárias para a aplicação.
3. Configure a aplicação para importar as configurações do Config Server.
4. Garanta que o Config Server tenha acesso ao diretório de configuração.
5. Verifique as configurações resolvidas pelo endpoint correspondente.

Por exemplo, uma aplicação com o nome `billing-service` utilizaria:

```text
config-repo/billing-service.properties
```

## Diretrizes de desenvolvimento

- Mantenha as configurações específicas de cada aplicação no respectivo arquivo `.properties`.
- Utilize placeholders de variáveis de ambiente para valores que dependem do ambiente de execução.
- Nunca armazene credenciais, tokens ou outros segredos neste repositório.
- Evite duplicar configurações entre serviços, exceto quando houver necessidade explícita de comportamento ou responsabilidade independente.
- Mantenha explícitos o schema do banco de dados e a configuração das migrações.
- Trate alterações de configuração como alterações de comportamento da aplicação e revise-as adequadamente.
- Não presuma que uma propriedade é suportada apenas porque pode ser declarada. Verifique se a aplicação consumidora realmente a utiliza.

## Escopo atual

Funcionalidades implementadas:

- [x] Integração com Spring Cloud Config Server.
- [x] Backend de configuração baseado no sistema de arquivos (`native`).
- [x] Configuração centralizada do API Gateway.
- [x] Configuração centralizada do Import Management Service.
- [x] Configuração centralizada do Siscomex Integration Service.
- [x] Sobrescrita de valores por variáveis de ambiente.
- [x] Montagem do diretório de configuração como somente leitura no Docker Compose.

Funcionalidades ainda não implementadas:

- [ ] Backend de configuração baseado em Git.
- [ ] Criptografia de propriedades sensíveis.
- [ ] Atualização dinâmica das configurações e propagação entre serviços.
- [ ] Perfis separados para desenvolvimento, homologação e produção.
- [ ] Auditoria e versionamento de alterações de configuração.

Esses itens representam possíveis melhorias futuras, não funcionalidades disponíveis atualmente.

## Documentação relacionada

- [Config Server](../config-server/README.md)
- [API Gateway](../api-gateway/README.md)
- [Import Management Service](../import-management-service/README.md)
- [Siscomex Integration Service](../siscomex-integration-service/README.md)
- [Visão geral do projeto](../README.md)
