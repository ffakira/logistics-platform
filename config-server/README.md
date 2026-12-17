# Config Server

Serviço centralizado de configuração da Logistics Platform, desenvolvido com Spring Boot e Spring Cloud Config Server.

O Config Server disponibiliza configurações específicas para cada aplicação por meio de endpoints HTTP. Atualmente, utiliza o backend nativo (*native filesystem backend*) do Spring Cloud Config para ler arquivos `.properties` do diretório `config-repo`.

## Responsabilidades

- Disponibilizar configurações externas às aplicações Spring Boot.
- Resolver configurações pelo nome da aplicação e perfil ativo.
- Centralizar propriedades compartilhadas da plataforma.
- Permitir sobrescrita de valores por variáveis de ambiente.
- Manter as configurações separadas dos projetos individuais dos serviços.

O Config Server não é responsável por dados de negócio nem participa diretamente dos fluxos de importação ou das operações aduaneiras.

## Stack tecnológica

| Área | Tecnologia |
|---|---|
| Linguagem | Java 25 |
| Framework | Spring Boot 4.2.0 |
| Gerenciamento de configuração | Spring Cloud Config 2026.0.0 |
| Backend de configuração | Native filesystem |
| Monitoramento | Spring Boot Actuator |
| Build | Maven |
| Contêineres | Docker |

## Estrutura do projeto

```text
config-server/
├── src/
│   └── main/
│       ├── java/
│       │   └── dev/akiraff/configserver/
│       │       └── ConfigServerApplication.java
│       └── resources/
│           └── application.properties
├── pom.xml
└── mvnw
```

## Configuração

O serviço é configurado em:

```text
src/main/resources/application.properties
```

Configuração atual:

```properties
spring.application.name=config-server

server.port=8888

spring.profiles.active=native

spring.cloud.config.server.native.search-locations=file:../config-repo
```

### Backend nativo

O perfil `native` instrui o Spring Cloud Config a carregar os arquivos diretamente do sistema de arquivos.

Na execução local, o diretório utilizado é:

```text
file:../config-repo
```

A estrutura atual do repositório de configuração é:

```text
config-repo/
├── api-gateway.properties
├── import-management-service.properties
└── siscomex-integration-service.properties
```

O Config Server resolve os arquivos de acordo com o nome da aplicação e o perfil solicitado.

## API de configuração

O Spring Cloud Config disponibiliza as propriedades por meio de uma API HTTP.

Formato:

```http
GET /{application}/{profile}
```

### Aplicações configuradas

| Aplicação | Endpoint |
|---|---|
| API Gateway | `GET /api-gateway/default` |
| Import Management Service | `GET /import-management-service/default` |
| Siscomex Integration Service | `GET /siscomex-integration-service/default` |

### Exemplos

Consultar a configuração do API Gateway:

```bash
curl http://localhost:8888/api-gateway/default
```

Consultar a configuração do Import Management Service:

```bash
curl http://localhost:8888/import-management-service/default
```

Consultar a configuração do Siscomex Integration Service:

```bash
curl http://localhost:8888/siscomex-integration-service/default
```

Uma resposta bem-sucedida contém as propriedades resolvidas, suas fontes e os metadados correspondentes.

## Integração com as aplicações

As aplicações Spring Boot consomem as configurações centralizadas utilizando `spring.config.import`.

Exemplo para execução local:

```properties
spring.config.import=optional:configserver:http://localhost:8888
```

No Docker Compose:

```properties
spring.config.import=optional:configserver:http://config-server:8888
```

O prefixo `optional:` permite que a aplicação continue sua inicialização quando o Config Server estiver indisponível.

Essa escolha favorece a disponibilidade, mas também significa que uma aplicação pode iniciar sem carregar as propriedades centralizadas. Portanto, a inicialização bem-sucedida não garante que todas as configurações remotas tenham sido carregadas.

As aplicações atualmente integradas são:

- `api-gateway`
- `import-management-service`
- `siscomex-integration-service`

## Docker Compose

O Config Server utiliza o Dockerfile compartilhado na raiz do repositório.

Sua configuração no `compose.yml`:

```yaml
config-server:
  build:
    context: .
    dockerfile: Dockerfile
    args:
      SERVICE: config-server
  container_name: config-server
  ports:
    - "8888:8888"
  environment:
    SPRING_PROFILES_ACTIVE: native
    SPRING_CLOUD_CONFIG_SERVER_NATIVE_SEARCH_LOCATIONS: file:/config-repo
  volumes:
    - ./config-repo:/config-repo:ro
```

O diretório `config-repo` do host é montado no contêiner como somente leitura.

Isso permite que os arquivos de configuração permaneçam versionados no repositório, enquanto o Config Server os consome sem modificar seu conteúdo.

### Inicializar o serviço

Execute na raiz do repositório:

```bash
docker compose up -d --build config-server
```

Verifique o estado do contêiner:

```bash
docker compose ps config-server
```

Consulte os logs:

```bash
docker compose logs -f config-server
```

Verifique a saúde da aplicação:

```bash
curl http://localhost:8888/actuator/health
```

## Considerações operacionais

### Disponibilidade da configuração

O Config Server é uma dependência compartilhada pelas aplicações que importam configurações remotas.

O Docker Compose utiliza healthchecks e dependências de inicialização para aguardar a disponibilidade do serviço antes de iniciar seus clientes.

Entretanto, como a importação utiliza o prefixo `optional:`, a ordem de inicialização não garante que todas as propriedades tenham sido carregadas com sucesso.

### Alterações nas configurações

O backend nativo lê os arquivos diretamente do sistema de arquivos.

As alterações devem ser realizadas no diretório:

```text
config-repo/
```

A implementação atual não configura um mecanismo distribuído de refresh nem a propagação automática de alterações para aplicações em execução.

Portanto, modificar um arquivo `.properties` não garante que os serviços consumidores atualizem suas configurações automaticamente. Dependendo da propriedade alterada, será necessário reiniciar a aplicação.

### Segurança

Os endpoints de configuração atualmente não possuem autenticação ou autorização próprias.

Consequentemente:

- Não disponibilize o Config Server publicamente sem controles adicionais.
- Não armazene senhas, tokens ou credenciais diretamente nos arquivos versionados.
- Utilize variáveis de ambiente para valores sensíveis.
- Restrinja o acesso à rede aos serviços que realmente precisam consumir configurações.
- Considere autenticação e autorização antes de uma implantação em produção.

## Escopo atual

### Implementado

- [x] Spring Cloud Config Server.
- [x] Backend nativo baseado no sistema de arquivos.
- [x] Resolução de configuração por aplicação e perfil.
- [x] Endpoints HTTP de configuração.
- [x] Integração com API Gateway.
- [x] Integração com Import Management Service.
- [x] Integração com Siscomex Integration Service.
- [x] Integração com Docker Compose.
- [x] Montagem somente leitura do diretório de configuração.
- [x] Endpoint Actuator de saúde.

### Melhorias futuras

- [ ] Backend de configuração baseado em Git.
- [ ] Autenticação e autorização dos endpoints.
- [ ] Propriedades criptografadas.
- [ ] Perfis específicos para desenvolvimento, homologação e produção.
- [ ] Refresh e propagação de configurações.
- [ ] Versionamento e auditoria de alterações.
- [ ] Alta disponibilidade e resiliência operacional.

Essas melhorias são possibilidades futuras e não fazem parte das capacidades implementadas atualmente.

## Documentação relacionada

- [Repositório de Configuração](../config-repo/README.md)
- [API Gateway](../api-gateway/README.md)
- [Import Management Service](../import-management-service/README.md)
- [Siscomex Integration Service](../siscomex-integration-service/README.md)
- [Discovery Server](../discovery-server/README.md)
- [Visão Geral da Plataforma](../README.md)
