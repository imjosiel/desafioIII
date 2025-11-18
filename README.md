# Desafio III - CRUD de Produtos/Serviços, Pedidos e Itens

## Tecnologias
- Spring Boot 3 (Java 17)
- PostgreSQL
- JPA/Hibernate
- Bean Validation
- QueryDSL
- Maven
- JUnit 5

## Configuração
- Configuração do banco está em `src/main/resources/application.properties`. As credenciais são lidas do arquivo `.env` na raiz.
- Para testes, o perfil `test` usa H2 em `src/test/resources/application-test.properties`.

### .env (Neon PostgreSQL)
Crie um arquivo `.env` na raiz com:

```
spring.datasource.url=jdbc:postgresql://ep-hidden-dust-ahk703uz-pooler.c-3.us-east-1.aws.neon.tech/neondb_3?sslmode=require
spring.datasource.username=neondb_owner
spring.datasource.password=npg_oPpd0A7mxOyn
```

Observação: não utilize `channel_binding=require` com o driver JDBC. Caso prefira sem pooler, use:

```
spring.datasource.url=jdbc:postgresql://ep-hidden-dust-ahk703uz.c-3.us-east-1.aws.neon.tech/neondb_3?sslmode=require
```

Ao iniciar a aplicação, o Hibernate criará automaticamente os schemas/tabelas (`spring.jpa.hibernate.ddl-auto=update`).

## Executar
- Build e testes: `./mvnw clean test`
- Subir a aplicação: `./mvnw spring-boot:run`
- A API ficará em `http://localhost:8080`.

## Entidades
- `Produto`/`Serviço` com diferenciação por `tipo` (`PRODUTO` ou `SERVICO`) e `ativo`.
- `Pedido` com `status` (`ABERTO`/`FECHADO`) e `descontoPercentual` aplicado somente sobre itens de `PRODUTO`.
- `ItemPedido` associa `Pedido` e `Produto`.

## Regras de negócio
- Desconto apenas sobre total de produtos; permitido somente com pedido `ABERTO`.
- Não excluir produto/serviço associado a pedido.
- Não permitir adicionar produto desativado ao pedido.

## Endpoints principais
- `POST /produtos`, `GET /produtos`, `GET /produtos/{id}`, `PUT /produtos/{id}`, `DELETE /produtos/{id}`
- `POST /pedidos`, `GET /pedidos`, `GET /pedidos/{id}`, `PUT /pedidos/{id}`, `DELETE /pedidos/{id}`
- `PUT /pedidos/{id}/desconto`
- `POST /pedidos/{pedidoId}/itens`, `GET /pedidos/{pedidoId}/itens`, `DELETE /pedidos/{pedidoId}/itens/{itemId}`

## Filtros
- Produtos: `nome`, `tipo`, `ativo`, `precoMin`, `precoMax` (com paginação padrão Spring)
- Pedidos: `status`, `dataInicio`, `dataFim`, `valorMin`, `valorMax`

## Testes de API
- No diretório `curls para testes` há comandos `curl` prontos para importar no Insomnia/Postman.