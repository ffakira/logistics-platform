# Arquitetura de Persistência

## Padrão Repository

A camada de aplicação define interfaces de repositório (*ports*). A camada de infraestrutura implementa essas interfaces utilizando Spring Data JPA e PostgreSQL.

A aplicação depende de abstrações, e não de implementações específicas do banco de dados.

## Modelo de Domínio e Modelo de Persistência

Os objetos de domínio representam conceitos de negócio e aplicam as regras correspondentes.

As entidades JPA representam a estrutura do banco de dados e o ciclo de vida da persistência.

Essas representações são intencionalmente separadas. Um mapper é responsável por converter entre os dois modelos.

## Limites Transacionais

A aceitação de uma remessa deve persistir a remessa, os endereços do remetente e do destinatário e o evento inicial de rastreamento dentro de uma única transação de banco de dados.

Se qualquer operação falhar, toda a transação deve sofrer rollback.

Essa garantia evita que uma remessa seja criada parcialmente, sem seus dados relacionados ou seu evento inicial de rastreamento.

## Controle de Concorrência

A coluna `shipments.version` está prevista para implementar controle de concorrência otimista por meio da anotação JPA `@Version`.

Esse mecanismo permite detectar atualizações concorrentes e evitar que uma operação sobrescreva silenciosamente alterações realizadas por outra transação.

A implementação deve ser considerada concluída somente após a configuração da entidade, a migração correspondente e os testes de concorrência.

## Tecnologias

- Spring Data JPA
- Hibernate
- PostgreSQL
- Flyway
- Gerenciamento de transações do Spring
