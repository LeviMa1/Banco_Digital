# Banco Digital API

Essa é uma API REST simples para simular um banco digital. O objetivo principal é permitir transferências entre contas e consultar o histórico de movimentações, garantindo que duas transferências não mexam no saldo da mesma conta ao mesmo tempo.

Foi desenvolvida com **Spring Boot 4**, **Java 17**, **H2** e **Maven**, como parte do teste técnico descrito no arquivo `teste_java.pdf`.

## O que a API faz

- Cria e consulta contas bancárias (nome + saldo).
- Transfere valores entre contas, desde que haja saldo suficiente.
- Lista as movimentações de uma conta (enviadas e recebidas), ordenadas por data.
- Simula o envio de notificações para origem e destino da transferência.
- Expõe documentação interativa via Swagger.

## Tecnologias usadas

Java 17, Spring Boot 4.1.0, Spring Data JPA, H2, Maven, Lombok, Springdoc OpenAPI 3.0.3, JUnit 5 e Mockito.

## Como rodar

Precisa ter o JDK 17+ instalado. O projeto já vem com o Maven wrapper, então não precisa instalar o Maven separadamente.

No Linux/Mac:

```bash
./mvnw clean install
./mvnw spring-boot:run
```

No Windows (PowerShell):

```powershell
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```

A aplicação sobe em `http://localhost:8080`. Acessar a raiz (`/`) redireciona automaticamente para o Swagger.

### URLs úteis

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- H2 Console: `http://localhost:8080/h2-console`

### Rodar os testes

```bash
./mvnw test
```

## Endpoints

**Contas**

- `POST /api/accounts` — cria uma conta
- `GET /api/accounts` — lista todas as contas
- `GET /api/accounts/{id}` — consulta uma conta

**Transferências**

- `POST /api/transfers` — executa uma transferência
- `GET /api/transfers/account/{accountId}` — movimentações da conta

### Exemplos com curl

Criar conta:

```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{"name":"João Silva","initialBalance":1000.00}'
```

Transferir:

```bash
curl -X POST http://localhost:8080/api/transfers \
  -H "Content-Type: application/json" \
  -d '{"sourceAccountId":1,"destinationAccountId":2,"amount":200.00}'
```

## Testando no Postman

A forma mais fácil é importar a collection pelo OpenAPI:

1. Inicie a aplicação.
2. No Postman, clique em **Import** → **Link**.
3. Cole: `http://localhost:8080/v3/api-docs`.
4. Clique em **Import**.

Pronto, todos os endpoints aparecem prontos para testar.

Se preferir criar manualmente, as requisições são simples: método, URL e um JSON no body. O header `Content-Type: application/json` é necessário nos POSTs.

## Como o projeto está organizado

- `entity` — as classes de domínio (`Account`, `Transfer`) e o enum `TransferStatus`.
- `repository` — interfaces JPA. `AccountRepository` usa lock pessimista para proteger o saldo em concorrência. `TransferRepository` usa uma query JPQL para buscar as movimentações.
- `dto` — records para entrada e saída de dados, com validações.
- `service` — regras de negócio. `TransferService` faz a transferência de forma atômica.
- `controller` — endpoints REST.
- `exception` — exceções de domínio e o handler global de erros.
- `config` — configuração do Swagger/OpenAPI.

## Decisões de design

O desafio principal era garantir consistência em transferências simultâneas. Para isso, usei lock pessimista (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) no `findById` de `AccountRepository`. Também mantive um campo `@Version` na entidade `Account` como segunda camada de proteção (versionamento otimista).

A transferência inteira roda dentro de uma transação: ou o débito, crédito e registro da movimentação são salvos juntos, ou nada é salvo.

Escolhi o H2 em memória para facilitar a execução local e dos testes, sem depender de banco externo. Em produção bastaria trocar a URL do datasource.

A `NotificationService` é apenas uma simulação por log, já que o foco do teste era a transferência em si.

## O que pode melhorar

- Adicionar autenticação e autorização nos endpoints.
- Trocar o banco H2 por PostgreSQL/MySQL em produção.
- Implementar retry em caso de conflito de versão (`OptimisticLockException`).
- Criar mais cenários de teste, especialmente testes de integração com concorrência real.
- Melhorar as notificações, integrando com um serviço real ou fila.

## Autor

Levi Marques
