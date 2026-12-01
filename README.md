
# Lanchonete API

Projeto Multidisciplinar Back-End — UNINTER.

## 1. Objetivo

Desenvolvimento de uma API REST para gerenciamento de uma lanchonete, contemplando cadastro de usuários, clientes, produtos, pedidos, controle de estoque e pagamentos simulados.

## 2. Tecnologias utilizadas

- Java 21
- Spring Boot 4.1.2
- Spring Data JPA
- Spring Security
- JWT
- BCrypt
- Maven
- Banco de dados H2
- Swagger / OpenAPI
- Postman
- Eclipse IDE
- Git e GitHub

## 3. Funcionalidades implementadas

- Cadastro e autenticação de usuários.
- Controle de acesso por perfil.
- Gerenciamento de produtos e clientes.
- Criação e acompanhamento de pedidos.
- Controle de estoque.
- Reposição de estoque no cancelamento.
- Pagamento simulado.
- Atendimento multicanal.
- Tratamento de exceções.
- Registro de auditoria.
- Persistência de dados.

## 4. Segurança

A autenticação utiliza tokens JWT e as senhas são armazenadas com BCrypt.

Perfis de acesso:

- CLIENTE
- ATENDENTE
- GERENTE
- ADMIN

A chave JWT é configurada por meio da variável de ambiente JWT_SECRET, evitando sua exposição no código-fonte.

## 5. Como executar

### Pré-requisitos

- Java 21
- Git
- Conexão com a internet para baixar as dependências Maven.

### Clonar o repositório

```bash
git clone https://github.com/vinicius-dev-oliveira-mendes/lanchonete-api.git
cd lanchonete-api
```

### Configurar a chave JWT

No Windows, utilizando PowerShell:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
```

### Executar a aplicação

No mesmo terminal:

```powershell
.\mvnw.cmd spring-boot:run
```

A aplicação estará disponível em:

http://localhost:8080

O banco H2 utiliza persistência local em arquivo, com criação e atualização das tabelas pelo JPA.

## 6. Documentação da API

Swagger UI:

http://localhost:8080/swagger-ui/index.html

OpenAPI:

http://localhost:8080/v3/api-docs

## 7. Principais endpoints

| Método | Endpoint | Finalidade |
|---|---|---|
| POST | /usuarios | Cadastro de usuário |
| POST | /login | Autenticação |
| GET | /produtos | Listar produtos |
| POST | /produtos | Cadastrar produto |
| GET | /clientes | Listar clientes |
| GET | /pedidos | Listar pedidos |
| POST | /pedidos | Criar pedido |
| GET | /pedidos/{id} | Consultar pedido |
| PUT | /pedidos/{id}/status | Atualizar status |
| PUT | /pedidos/{id}/pagamento | Processar pagamento simulado |
| DELETE | /pedidos/{id} | Excluir pedido |

Os endpoints protegidos exigem autenticação e permissões compatíveis com o perfil do usuário.

## 8. Testes

A coleção de testes está disponível na raiz do repositório:

Lanchonete_API_Publica.postman_collection.json

Importe o arquivo no Postman, execute a aplicação localmente e configure as credenciais, os tokens e os identificadores necessários para os testes.

## 9. Melhorias futuras

- Gerenciamento de múltiplas unidades.
- Programa de fidelidade e resgate de pontos.
- Promoções e campanhas.
- Integração com gateway de pagamento real.

## 10. Autor

Vinicius de Oliveira Mendes

Análise e Desenvolvimento de Sistemas — UNINTER.

2026.
