# Discovery Server

O Discovery Server fornece registro e descoberta de serviços para a Logistics Platform utilizando o Netflix Eureka.

Ele funciona como um registro centralizado, permitindo que aplicações Spring Boot independentes registrem suas instâncias e descubram outros serviços sem depender de endereços de rede fixos.

## Responsabilidades

- Disponibilizar um registro centralizado de serviços.
- Receber registros das instâncias das aplicações.
- Manter informações sobre as instâncias registradas.
- Permitir que os serviços descubram outras instâncias registradas.
- Dar suporte à comunicação entre serviços por meio de identificadores lógicos.
- Permitir o roteamento dinâmico pelo API Gateway.

## Arquitetura

```text
                   Discovery Server
                    Netflix Eureka
                     localhost:8761
                           |
               +-----------+-----------+
               |           |           |
               v           v           v
          API Gateway  Import       Siscomex
                       Management   Integration
                       Service      Service
```

As aplicações clientes registram suas instâncias no Eureka utilizando a identidade do serviço e seu endereço de rede.

O API Gateway utiliza a descoberta de serviços para localizar as instâncias registradas ao encaminhar requisições.

## Stack tecnológica

| Tecnologia | Finalidade |
|---|---|
| Java 25 | Runtime da aplicação |
| Spring Boot 4.2.0 | Framework da aplicação |
| Spring Cloud 2026.0.0 | Integração com serviços cloud |
| Netflix Eureka Server | Registro e descoberta de serviços |
| Spring Boot Actuator | Endpoints de saúde da aplicação |
| Maven | Build e gerenciamento de dependências |
| Docker | Containerização |
| Docker Compose | Orquestração da infraestrutura local |

## Configuração

A configuração da aplicação está localizada em:

```text
src/main/resources/application.properties
```

Configuração atual:

```properties
spring.application.name=discovery-server

server.port=8761

eureka.client.register-with-eureka=false
eureka.client.fetch-registry=false
```

### Propriedades

| Propriedade | Descrição |
|---|---|
| `spring.application.name` | Identificador da aplicação |
| `server.port` | Porta HTTP do registro |
| `eureka.client.register-with-eureka=false` | Impede que o servidor registre a si próprio como cliente |
| `eureka.client.fetch-registry=false` | Impede que o servidor busque a lista de serviços de outro registro |

O Discovery Server atua como registro, e não como um cliente Eureka convencional.

As aplicações clientes configuram a URL do registro em suas próprias configurações ou por meio de variáveis de ambiente.

## Eureka Dashboard

Após iniciar o serviço, o dashboard do Eureka estará disponível em:

[http://localhost:8761](http://localhost:8761)

O dashboard permite visualizar as instâncias registradas, seus estados e as informações disponíveis sobre cada instância.

O registro também disponibiliza seu endpoint de saúde pelo Spring Boot Actuator:

```http
GET http://localhost:8761/actuator/health
```

Exemplo:

```bash
curl -i http://localhost:8761/actuator/health
```

## Executando localmente

### Docker Compose

A partir da raiz do repositório:

```bash
docker compose -f compose.yml up -d --build discovery-server
```

Verifique o container:

```bash
docker compose -f compose.yml ps discovery-server
```

Consulte os logs:

```bash
docker compose -f compose.yml logs -f discovery-server
```

O serviço fica disponível em:

```text
http://localhost:8761
```

### Maven

A partir da raiz do repositório:

```bash
cd discovery-server
./mvnw spring-boot:run
```

Para compilar a aplicação:

```bash
./mvnw clean package
```

Para compilar sem executar os testes:

```bash
./mvnw clean package -DskipTests
```

## Integração com outros serviços

As aplicações clientes precisam configurar o Eureka para utilizar o Discovery Server.

Exemplo:

```properties
eureka.client.service-url.defaultZone=${EUREKA_URL:http://localhost:8761/eureka/}
```

No Docker Compose, o endereço interno do registro é:

```text
http://discovery-server:8761/eureka/
```

### Registro de serviços

Quando uma aplicação cliente é iniciada, ela registra sua instância no Eureka.

O registro contém informações necessárias para que outros serviços localizem a instância, incluindo sua identidade e endereço de rede.

### Descoberta de serviços

As aplicações podem localizar serviços por meio de identificadores lógicos, sem precisar manter endereços estáticos de hosts e portas.

Por exemplo, o API Gateway pode encaminhar requisições de remessas para as instâncias registradas de:

```text
import-management-service
```

Isso permite alterar os endereços de rede das instâncias sem exigir que os consumidores atualizem suas configurações de destino.

## Integração com Docker Compose

O arquivo `compose.yml`, na raiz do projeto, define o container do Discovery Server.

Configuração atual:

```yaml
discovery-server:
  build:
    context: .
    dockerfile: Dockerfile
    args:
      SERVICE: discovery-server
  container_name: discovery-server
  ports:
    - "8761:8761"
  healthcheck:
    test: ["CMD-SHELL", "curl -fsS http://localhost:8761/actuator/health || exit 1"]
    interval: 10s
    timeout: 5s
    retries: 15
    start_period: 30s
```

Os serviços dependentes utilizam o nome do serviço no Compose para se comunicar com o registro.

O API Gateway e os demais serviços clientes possuem dependências configuradas para aguardar o estado saudável do Discovery Server durante a inicialização local.

## Diretrizes de desenvolvimento

- Mantenha o Discovery Server focado no registro e na descoberta de serviços.
- Não implemente regras de negócio no registro.
- Não utilize endereços IP fixos dos containers para descoberta de serviços.
- Configure as aplicações clientes por meio de variáveis de ambiente ou configuração centralizada.
- Mantenha a configuração do registro separada das configurações individuais dos serviços.
- Garanta que os serviços dependentes aguardem a disponibilidade do registro durante a inicialização local.
- Monitore a saúde do registro e o estado das instâncias registradas.
- Evite expor publicamente o registro sem controles adequados de rede e segurança.

## Considerações operacionais

A implementação atual é destinada ao desenvolvimento local e aos testes de integração.

Antes de utilizar em produção, avalie:

- Autenticação e controle de acesso ao dashboard e aos endpoints do Eureka.
- TLS para a comunicação com o registro.
- Isolamento de rede e regras de firewall.
- Alta disponibilidade e comportamento em caso de falha do registro.
- Configurações de renovação e expiração dos leases das instâncias.
- Políticas de health check e readiness.
- Monitoramento e alertas.
- Topologia de implantação e configuração de rede.

Uma única instância do Discovery Server representa um ponto único de falha. Os requisitos de disponibilidade de produção devem determinar se uma implantação replicada do Eureka é necessária.

## Status do projeto

O Discovery Server está implementado e integrado ao ambiente local do Docker Compose.

Capacidades atuais:

- [x] Aplicação Spring Boot.
- [x] Configuração do Netflix Eureka Server.
- [x] Porta dedicada (`8761`).
- [x] Configuração como registro independente.
- [x] Integração com o processo de build da imagem Docker.
- [x] Definição do serviço no Docker Compose.
- [x] Endpoint de saúde do Actuator.
- [x] Integração com a infraestrutura de descoberta de serviços da plataforma.

O endurecimento da configuração para produção e a implementação de alta disponibilidade permanecem como trabalhos futuros.

## Documentação relacionada

- [Logistics Platform](../README.md)
- [Roadmap de Integrações](../docs/roadmap/integrations.md)
- [Netflix Eureka](https://github.com/Netflix/eureka)
- [Spring Cloud Netflix](https://docs.spring.io/spring-cloud-netflix/reference/)
