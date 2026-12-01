# Plano de Testes - Lanchonete API

## 1. Objetivo

Validar as funcionalidades da API REST, incluindo autenticação, autorização, gerenciamento de pedidos, controle de estoque e pagamento simulado.

## 2. Ambiente de testes

- Java 21
- Spring Boot
- Banco de dados H2
- Postman
- Swagger
- Autenticação JWT

## 3. Casos de testes positivos

| ID | Método | Endpoint | Teste | Resultado esperado |
|---|---|---|---|---|
| T01 | POST | /login | Autenticação com credenciais válidas | 200 - Token JWT |
| T02 | POST | /usuarios | Cadastro de usuário válido | 201 - Usuário cadastrado |
| T03 | GET | /produtos | Consulta de produtos com token válido | 200 - Lista de produtos |
| T04 | POST | /pedidos | Criação de pedido com produto e estoque válidos | 200 - Pedido criado |
| T05 | PUT | /pedidos/{id}/status | Atualização do status do pedido | 200 - Status atualizado |
| T06 | PUT | /pedidos/{id}/pagamento | Simulação de pagamento aprovado | 200 - Pagamento aprovado |
| T07 | PUT | /pedidos/{id}/pagamento | Simulação de pagamento recusado | 200 - Pagamento recusado |
| T08 | PUT | /pedidos/{id}/status | Cancelamento de pedido | 200 - Estoque reposto |
| T09 | DELETE | /pedidos/{id} | Exclusão por administrador | 204 - Pedido excluído |

## 4. Casos de testes negativos

| ID | Método | Endpoint | Teste | Resultado esperado |
|---|---|---|---|---|
| T10 | GET | /pedidos | Requisição sem token | 401 - Não autenticado |
| T11 | DELETE | /pedidos/{id} | Exclusão com perfil CLIENTE | 403 - Acesso negado |
| T12 | POST | /pedidos | Produto inexistente | 404 - Produto não encontrado |
| T13 | POST | /pedidos | Quantidade superior ao estoque | 409 - Estoque insuficiente |
| T14 | POST | /usuarios | Cadastro com e-mail duplicado | 409 - Conflito |
| T15 | POST | /pedidos | Canal obrigatório não informado | 400 - Requisição inválida |
| T16 | POST | /pedidos | Quantidade negativa | 400 - Requisição inválida |
| T17 | GET | /pedidos/{id} | Cliente consultando pedido de outro cliente | 404 - Pedido não encontrado |

## 5. Auditoria

Verificar o registro das operações de criação, atualização, pagamento, cancelamento e exclusão de pedidos no arquivo de logs da aplicação.

## 6. Evidências

A coleção de requisições utilizada nos testes está disponível no repositório:

[Lanchonete API - Postman](../Lanchonete_API_Publica.postman_collection.json)

Os resultados esperados devem ser comparados com as respostas obtidas durante a execução dos testes no Postman e Swagger.
