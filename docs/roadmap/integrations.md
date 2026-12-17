# Roadmap de Integrações

**Status:** Em andamento  
**Última atualização:** 16/12/2026

## 1. Objetivo

Evoluir a plataforma de logística e integração aduaneira, conectando os serviços internos ao Portal Único Siscomex.

O foco atual é compreender e implementar corretamente os processos de importação e o ciclo de vida da DUIMP antes de introduzir novas abstrações ou expandir a arquitetura.

Este roadmap acompanha a evolução de:

- Gerenciamento de operações de importação.
- Ciclo de vida das declarações aduaneiras.
- Integração com as APIs do Siscomex.
- Autenticação e gerenciamento de credenciais externas.
- Recebimento e processamento de notificações.
- Comunicação HTTP entre serviços.
- Consistência dos dados e tratamento de falhas.
- Testes, segurança e observabilidade.

Uma tarefa só deve ser marcada como concluída após implementação e verificação.

## 2. Arquitetura atual

### Serviços e infraestrutura

| Componente | Responsabilidade |
|---|---|
| API Gateway | Entrada HTTP, roteamento e validação de JWT |
| Import Management Service | Operações de importação e gerenciamento de remessas |
| Siscomex Integration Service | Declarações aduaneiras e integração com o Siscomex |
| Config Server | Configuração centralizada |
| Discovery Server | Registro e descoberta de serviços |
| PostgreSQL | Persistência dos dados da aplicação |
| Keycloak | Identidade e controle de acesso |

### Comunicação entre serviços

Os serviços de negócio se comunicam por APIs HTTP explícitas.

O `import-management-service` consulta o `siscomex-integration-service` para validar e recuperar informações de declarações aduaneiras. Cada serviço mantém a responsabilidade pelos próprios dados.

O recebimento de notificações do Siscomex ocorre por webhook HTTP.

### Decisão arquitetural: sem Kafka

Kafka, outbox transacional e consumidores de eventos foram removidos da arquitetura.

A decisão foi tomada porque a infraestrutura de mensageria introduzia complexidade operacional e abstrações que não estavam justificadas pelo entendimento atual do domínio aduaneiro.

A prioridade é compreender o ciclo de vida real da DUIMP e implementar os fluxos necessários de forma explícita.

Não faz parte do escopo atual reintroduzir Kafka, outbox ou comunicação assíncrona entre microsserviços sem uma necessidade funcional comprovada.

### Princípios de integração

1. Cada serviço é responsável pelos próprios dados e regras de negócio.
2. A comunicação entre serviços ocorre por contratos HTTP explícitos.
3. Nenhum serviço acessa diretamente as tabelas pertencentes a outro serviço.
4. Integrações externas devem tratar autenticação, timeout e indisponibilidade.
5. Operações repetidas não devem gerar efeitos de negócio duplicados.
6. Estados internos devem representar conceitos de negócio compreendidos e documentados.
7. Respostas simuladas não devem ser apresentadas como operações realizadas no Siscomex.
8. Novas abstrações devem resolver problemas reais do domínio.

---

## 3. Fase 1: Operações de importação e declarações aduaneiras

**Prioridade:** Alta  
**Status:** Implementação inicial concluída; validações adicionais pendentes.

### 3.1 Associação entre remessas e declarações

- [x] Implementar consulta de declaração pelo identificador interno.
- [x] Implementar cliente HTTP no Import Management Service.
- [x] Validar a existência da remessa antes da associação.
- [x] Validar a existência da declaração por meio do serviço aduaneiro.
- [x] Persistir a associação no banco de dados do serviço de importação.
- [x] Impedir associações duplicadas.
- [x] Retornar `201 Created` em associações bem-sucedidas.
- [x] Retornar `404 Not Found` quando a declaração não existir.
- [x] Retornar `409 Conflict` para associações duplicadas.

### 3.2 Consulta de associações

- [x] Consultar associações por remessa.
- [x] Incluir declarações associadas na resposta da remessa.
- [x] Recuperar remessa e associações por um único endpoint.

Endpoint:

```http
GET /api/shipments/{trackingNumber}
```

As declarações associadas são retornadas na propriedade `customsDeclarations`.

Não existe um endpoint independente para consultar as associações nesta implementação.

### Verificações pendentes

- [ ] Validar o comportamento quando a remessa não existir.
- [ ] Validar a indisponibilidade do serviço aduaneiro durante a associação.
- [ ] Validar consultas com múltiplas declarações.
- [ ] Validar consultas sem declarações associadas.
- [ ] Verificar consistência da resposta quando existem associações.

**Critério de conclusão**

Um cliente deve conseguir consultar uma remessa e suas declarações associadas sem acesso direto ao banco de dados de outro serviço.

---

## 4. Fase 2: Entendimento do domínio e ciclo de vida da DUIMP

**Prioridade:** Crítica  
**Status:** Em investigação.

Esta fase precede a expansão das operações de integração.

A implementação deve partir do entendimento do processo aduaneiro real, e não de abstrações técnicas escolhidas antecipadamente.

### 4.1 Levantamento do processo

- [ ] Estudar a documentação oficial do Portal Único Siscomex.
- [ ] Identificar as etapas do ciclo de vida da DUIMP.
- [ ] Identificar os atores envolvidos em cada etapa.
- [ ] Identificar quais operações iniciam ou alteram cada etapa.
- [ ] Identificar as condições necessárias para cada transição.
- [ ] Identificar quais informações são fornecidas pelo importador.
- [ ] Identificar quais informações são retornadas pelo Siscomex.
- [ ] Identificar os eventos e notificações disponibilizados pelo sistema externo.
- [ ] Diferenciar estados da declaração, estados de processamento e resultados de validação.
- [ ] Documentar as operações que dependem de permissões ou condições específicas.

### 4.2 Modelo de domínio

- [ ] Definir os conceitos centrais do domínio aduaneiro.
- [ ] Definir o ciclo de vida interno da declaração.
- [ ] Documentar transições permitidas e condições de negócio.
- [ ] Definir a relação entre declaração, versões, itens e demais informações.
- [ ] Definir como representar diagnósticos e pendências.
- [ ] Definir como representar respostas e situações retornadas pelo Siscomex.
- [ ] Identificar quais dados precisam de histórico.
- [ ] Definir quais informações são temporárias e quais devem ser persistidas.
- [ ] Garantir que o modelo interno não invente estados que não correspondam ao processo real.

### 4.3 Documentação do fluxo

- [ ] Criar um diagrama do ciclo de vida da DUIMP.
- [ ] Documentar os comandos e consultas disponíveis em cada etapa.
- [ ] Documentar as condições e pré-requisitos das operações.
- [ ] Documentar as respostas esperadas e os possíveis erros.
- [ ] Documentar o comportamento das notificações recebidas.
- [ ] Registrar decisões arquiteturais decorrentes do entendimento do domínio.

**Critério de conclusão**

A equipe deve conseguir explicar o ciclo de vida da DUIMP, suas transições, operações, dependências e notificações antes de implementar novos fluxos de negócio.

---

## 5. Fase 3: Gerenciamento de credenciais Siscomex

**Prioridade:** Alta  
**Dependência:** Fase 2  
**Status:** Não iniciado.

### 5.1 Configuração de credenciais

- [ ] Documentar o processo oficial de geração e utilização de credenciais.
- [ ] Identificar certificados, credenciais e perfis necessários.
- [ ] Definir o modelo de configuração da integração.
- [ ] Definir como as credenciais serão associadas às empresas.
- [ ] Implementar persistência segura das credenciais, quando necessária.
- [ ] Criptografar informações sensíveis em repouso.
- [ ] Impedir exposição de credenciais em logs e respostas HTTP.
- [ ] Definir políticas de expiração e revogação.
- [ ] Validar a configuração antes de habilitar uma integração.

### 5.2 Administração da integração

- [ ] Definir os limites de propriedade e acesso às credenciais.
- [ ] Implementar operações de configuração da integração.
- [ ] Implementar ativação e desativação.
- [ ] Documentar procedimentos de rotação de credenciais.
- [ ] Definir tratamento para credenciais inválidas ou expiradas.

**Critério de conclusão**

Um operador autorizado deve conseguir configurar e administrar uma integração Siscomex sem expor informações sensíveis por APIs, logs ou consultas ao banco de dados.

---

## 6. Fase 4: Autenticação Siscomex

**Prioridade:** Crítica  
**Dependência:** Fase 3  
**Status:** Não iniciado.

### 6.1 Fluxo de autenticação

- [ ] Documentar o protocolo oficial de autenticação.
- [ ] Identificar os requisitos de autenticação por certificado.
- [ ] Implementar a solicitação de autenticação.
- [ ] Interpretar e armazenar tokens de forma segura.
- [ ] Implementar tratamento de tokens CSRF, quando exigidos.
- [ ] Controlar expiração dos tokens.
- [ ] Implementar renovação ou nova autenticação.
- [ ] Tratar credenciais revogadas ou inválidas.
- [ ] Evitar solicitações concorrentes desnecessárias de autenticação.

### 6.2 Tratamento de falhas

- [ ] Definir timeouts de autenticação.
- [ ] Tratar indisponibilidade temporária.
- [ ] Evitar ciclos infinitos de tentativas.
- [ ] Registrar falhas sem expor segredos.
- [ ] Disponibilizar informações de saúde da integração.

**Critério de conclusão**

O serviço deve conseguir autenticar-se no ambiente de validação do Siscomex, administrar o ciclo de vida da autenticação e tratar falhas esperadas.

---

## 7. Fase 5: Integração com as APIs do Siscomex

**Prioridade:** Crítica  
**Dependência:** Fases 2 e 4  
**Status:** Parcialmente implementado.

### 7.1 Cliente HTTP externo

- [ ] Consolidar o cliente de integração Siscomex.
- [ ] Centralizar as configurações da API externa.
- [ ] Definir timeouts de conexão e resposta.
- [ ] Padronizar o tratamento de erros HTTP.
- [ ] Preservar códigos de erro relevantes do sistema externo.
- [ ] Registrar identificadores de requisição quando disponibilizados.
- [ ] Evitar exposição de credenciais e dados sensíveis.
- [ ] Definir estratégias de retry somente para operações seguras e recuperáveis.

### 7.2 Operações aduaneiras

- [x] Implementar o domínio de declarações aduaneiras.
- [x] Implementar persistência de declarações.
- [x] Implementar consulta local por identificador.
- [x] Implementar estrutura inicial para operações DUIMP.
- [x] Implementar endpoints de modelos DUIMP.
- [x] Implementar estrutura de solicitação e consulta de diagnósticos.
- [ ] Validar consultas de declarações contra a API oficial.
- [ ] Completar as operações DUIMP identificadas na Fase 2.
- [ ] Avaliar operações DU-E conforme o escopo do produto.
- [ ] Mapear respostas externas para os modelos internos.
- [ ] Validar dados retornados pelo Siscomex.
- [ ] Persistir referências externas e histórico de consultas.
- [ ] Tratar declarações inexistentes ou indisponíveis.
- [ ] Validar cenários de indisponibilidade externa.

### 7.3 Notificações e sincronização

- [x] Implementar endpoint de recebimento de notificações Siscomex.
- [x] Validar segredo configurado para o webhook.
- [x] Validar o tipo de notificação.
- [x] Validar o formato JSON recebido.
- [x] Implementar proteção contra notificações duplicadas.
- [x] Persistir notificações recebidas.
- [ ] Validar autenticação e requisitos de assinatura conforme a especificação oficial.
- [ ] Confirmar o mapeamento entre notificações e estados internos.
- [ ] Verificar o comportamento para notificações fora de ordem.
- [ ] Validar o processamento no ambiente oficial de validação.

**Critério de conclusão**

O serviço deve executar as operações previstas no domínio, receber notificações válidas e manter os dados internos consistentes com as informações fornecidas pelo Siscomex.

---

## 8. Fase 6: Comunicação entre serviços

**Prioridade:** Alta  
**Status:** Comunicação HTTP implementada; robustez adicional pendente.

A comunicação entre serviços deve permanecer explícita e baseada nas necessidades funcionais atuais.

### 8.1 Comunicação HTTP

- [x] Implementar consulta de declarações pelo serviço de importação.
- [x] Separar a propriedade dos dados entre os serviços.
- [x] Implementar autenticação entre serviços.
- [ ] Documentar contratos HTTP internos.
- [ ] Padronizar respostas de erro entre serviços.
- [ ] Definir políticas de timeout.
- [ ] Implementar retries limitados quando forem seguros.
- [ ] Tratar indisponibilidade de serviços dependentes.
- [ ] Garantir que operações repetidas não produzam efeitos duplicados.

### 8.2 Decisões de comunicação

- [x] Remover Kafka da arquitetura.
- [x] Remover a dependência de broker no ambiente local.
- [x] Priorizar contratos HTTP explícitos.
- [x] Evitar abstrações de mensageria sem necessidade de domínio comprovada.
- [ ] Documentar os limites e responsabilidades dos contratos internos.
- [ ] Reavaliar mecanismos de comunicação somente quando os requisitos funcionais justificarem.

**Critério de conclusão**

Os serviços devem trocar as informações necessárias sem dependência de acesso compartilhado ao banco de dados ou de infraestrutura de mensageria não justificada.

---

## 9. Fase 7: Resiliência, observabilidade e auditoria

**Prioridade:** Alta  
**Status:** Pendente.

### 9.1 Resiliência

- [ ] Definir timeouts para chamadas HTTP internas.
- [ ] Definir timeouts para chamadas externas.
- [ ] Implementar retries limitados com backoff onde apropriado.
- [ ] Evitar retries para erros não recuperáveis.
- [ ] Avaliar circuit breakers para integrações externas.
- [ ] Tratar indisponibilidade temporária do Siscomex.
- [ ] Definir recuperação segura de operações com falha.
- [ ] Garantir idempotência nas operações que podem ser repetidas.
- [ ] Definir comportamento para operações interrompidas.

### 9.2 Observabilidade

- [ ] Introduzir correlation IDs entre serviços.
- [ ] Padronizar logs estruturados.
- [ ] Registrar identificadores de requisições externas.
- [ ] Registrar resultados das operações de integração.
- [ ] Expor informações de saúde das integrações.
- [ ] Monitorar falhas de autenticação.
- [ ] Monitorar tempos de resposta das APIs externas.
- [ ] Definir métricas operacionais relevantes.

### 9.3 Auditoria

- [ ] Registrar operações aduaneiras relevantes.
- [ ] Registrar datas e horários das operações.
- [ ] Registrar o sistema ou usuário responsável pela operação.
- [ ] Preservar referências externas.
- [ ] Preservar informações necessárias para investigação de falhas.
- [ ] Excluir credenciais e informações sensíveis dos registros.

**Critério de conclusão**

Um operador deve conseguir identificar uma integração com falha, compreender sua causa e determinar se a operação pode ser executada novamente com segurança.

---

## 10. Fase 8: Testes e entrega

**Prioridade:** Alta  
**Status:** Em andamento.

### 10.1 Testes automatizados

- [x] Testar associação entre remessas e declarações.
- [x] Testar processamento de notificações.
- [x] Testar proteção contra notificações duplicadas.
- [x] Executar a suíte de testes do Import Management Service.
- [x] Executar a suíte de testes do Siscomex Integration Service.
- [ ] Testar mapeamento de respostas externas.
- [ ] Testar falhas de autenticação.
- [ ] Testar expiração de credenciais.
- [ ] Testar timeout e indisponibilidade de serviços.
- [ ] Testar notificações fora de ordem.
- [ ] Expandir testes de integração ponta a ponta.
- [ ] Validar os fluxos reais no ambiente de validação.

### 10.2 Integração contínua e segurança

- [x] Configurar GitHub Actions para integração contínua.
- [x] Executar compilação e testes Maven.
- [x] Implementar análise estática com CodeQL.
- [x] Implementar revisão automatizada de dependências.
- [x] Configurar atualizações de dependências com Dependabot.
- [x] Validar os workflows existentes.

### 10.3 Documentação

- [x] Documentar responsabilidades dos serviços.
- [x] Documentar a arquitetura de integração.
- [ ] Documentar contratos das APIs.
- [ ] Documentar o ciclo de vida da DUIMP.
- [ ] Documentar autenticação Siscomex.
- [ ] Documentar tratamento e recuperação de falhas.
- [ ] Registrar decisões arquiteturais relevantes.
- [ ] Documentar procedimentos de desenvolvimento local.

**Critério de conclusão**

Outro desenvolvedor deve conseguir compilar, testar e executar a plataforma, compreender os limites entre os serviços e reproduzir os fluxos de integração documentados.

---

## 11. Regras de desenvolvimento

- Priorizar fluxos verticais completos em vez de iniciar várias funcionalidades incompletas.
- Compreender o domínio antes de introduzir novas abstrações.
- Consultar o código existente antes de adicionar componentes.
- Evitar microsserviços adicionais sem justificativa funcional.
- Manter regras de negócio nas camadas apropriadas.
- Isolar detalhes de APIs externas nos adaptadores de integração.
- Preferir contratos HTTP explícitos entre serviços.
- Utilizar restrições do banco de dados para proteger a integridade dos dados.
- Não assumir que uma operação externa foi concluída sem verificar sua resposta.
- Não confundir estados internos com estados oficiais do Siscomex.
- Não introduzir infraestrutura de mensageria sem uma necessidade concreta.
- Atualizar este roadmap conforme a implementação evoluir.
- Registrar decisões arquiteturais significativas.

## 12. Definição de concluído

Uma tarefa só pode ser marcada como concluída quando:

1. A implementação existe no repositório.
2. A aplicação compila.
3. Os testes relevantes passam.
4. O comportamento foi verificado.
5. Os cenários de erro foram considerados.
6. Os contratos HTTP estão documentados quando aplicável.
7. Nenhuma credencial ou informação sensível é exposta.
8. Os limites de responsabilidade dos serviços são respeitados.
9. A implementação corresponde ao comportamento esperado do domínio.

## 13. Acompanhamento do progresso

| Área | Status |
|---|---|
| Integração entre remessas e declarações | Implementada, verificações pendentes |
| Entendimento do ciclo de vida DUIMP | Em investigação |
| Gerenciamento de credenciais | Não iniciado |
| Autenticação Siscomex | Não iniciado |
| Integração com APIs aduaneiras | Parcialmente implementada |
| Recebimento de notificações | Implementação inicial concluída |
| Comunicação HTTP entre serviços | Implementada, robustez pendente |
| Resiliência e observabilidade | Pendente |
| Testes e entrega | Em andamento |

**Objetivo de longo prazo:** entregar uma plataforma de logística capaz de gerenciar operações de importação e integrar-se de forma segura e confiável à infraestrutura aduaneira brasileira.
