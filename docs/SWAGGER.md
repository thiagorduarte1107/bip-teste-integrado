# 📡 Documentação Swagger/OpenAPI

## 🎯 Acesso ao Swagger

### URLs Disponíveis

| Recurso | URL | Descrição |
|---------|-----|-----------|
| **Swagger UI** | http://localhost:8080/swagger-ui.html | Interface interativa |
| **OpenAPI JSON** | http://localhost:8080/api-docs | Especificação JSON |
| **OpenAPI YAML** | http://localhost:8080/api-docs.yaml | Especificação YAML |

---

## 📚 Visão Geral da API

### Informações Gerais

- **Título**: API de Gestão de Benefícios
- **Versão**: 1.0.0
- **Base URL**: http://localhost:8080
- **Formato**: JSON
- **Charset**: UTF-8

### Tecnologias

- Java 17
- Spring Boot 3.2.5
- Spring Data JPA
- Hibernate 6.4.4
- H2 Database (in-memory)

---

## 📋 Endpoints Documentados

### 1. Listar Todos os Benefícios

**GET** `/api/v1/beneficios`

Lista todos os benefícios cadastrados (ativos e inativos).

**Parâmetros**: Nenhum

**Resposta 200 OK**:
```json
[
  {
    "id": 1,
    "nome": "Beneficio A",
    "descricao": "Descrição do benefício A",
    "valor": 1000.00,
    "ativo": true,
    "version": 0
  }
]
```

**Exemplo cURL**:
```bash
curl -X GET "http://localhost:8080/api/v1/beneficios" \
  -H "accept: application/json"
```

---

### 2. Listar Benefícios Ativos

**GET** `/api/v1/beneficios/ativos`

Lista apenas os benefícios com status ativo.

**Parâmetros**: Nenhum

**Resposta 200 OK**:
```json
[
  {
    "id": 1,
    "nome": "Beneficio A",
    "descricao": "Descrição do benefício A",
    "valor": 1000.00,
    "ativo": true,
    "version": 0
  }
]
```

**Exemplo cURL**:
```bash
curl -X GET "http://localhost:8080/api/v1/beneficios/ativos" \
  -H "accept: application/json"
```

---

### 3. Buscar Benefício por ID

**GET** `/api/v1/beneficios/{id}`

Retorna um benefício específico pelo ID.

**Parâmetros**:
- `id` (path, required) - ID do benefício (Long)

**Resposta 200 OK**:
```json
{
  "id": 1,
  "nome": "Beneficio A",
  "descricao": "Descrição do benefício A",
  "valor": 1000.00,
  "ativo": true,
  "version": 0
}
```

**Resposta 404 Not Found**:
```json
{
  "error": "BENEFICIO_NAO_ENCONTRADO",
  "message": "Benefício com ID 999 não foi encontrado",
  "status": 404,
  "timestamp": "2025-11-10T00:00:00"
}
```

**Exemplo cURL**:
```bash
curl -X GET "http://localhost:8080/api/v1/beneficios/1" \
  -H "accept: application/json"
```

---

### 4. Criar Benefício

**POST** `/api/v1/beneficios`

Cria um novo benefício.

**Request Body** (application/json):
```json
{
  "nome": "Novo Benefício",
  "descricao": "Descrição do novo benefício",
  "valor": 750.00,
  "ativo": true
}
```

**Validações**:
- `nome`: Obrigatório, 3-100 caracteres
- `descricao`: Opcional, máximo 255 caracteres
- `valor`: Obrigatório, maior que 0, máximo 13 dígitos inteiros e 2 decimais
- `ativo`: Opcional, padrão true

**Resposta 201 Created**:
```json
{
  "id": 3,
  "nome": "Novo Benefício",
  "descricao": "Descrição do novo benefício",
  "valor": 750.00,
  "ativo": true,
  "version": 0
}
```

**Resposta 400 Bad Request** (Validação):
```json
{
  "nome": "Nome é obrigatório",
  "valor": "Valor deve ser positivo"
}
```

**Exemplo cURL**:
```bash
curl -X POST "http://localhost:8080/api/v1/beneficios" \
  -H "accept: application/json" \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Novo Benefício",
    "descricao": "Descrição do novo benefício",
    "valor": 750.00,
    "ativo": true
  }'
```

---

### 5. Atualizar Benefício

**PUT** `/api/v1/beneficios/{id}`

Atualiza um benefício existente.

**Parâmetros**:
- `id` (path, required) - ID do benefício (Long)

**Request Body** (application/json):
```json
{
  "nome": "Benefício Atualizado",
  "descricao": "Nova descrição",
  "valor": 1500.00,
  "ativo": true
}
```

**Resposta 200 OK**:
```json
{
  "id": 1,
  "nome": "Benefício Atualizado",
  "descricao": "Nova descrição",
  "valor": 1500.00,
  "ativo": true,
  "version": 1
}
```

**Resposta 404 Not Found**:
```json
{
  "error": "BENEFICIO_NAO_ENCONTRADO",
  "message": "Benefício com ID 999 não foi encontrado",
  "status": 404,
  "timestamp": "2025-11-10T00:00:00"
}
```

**Resposta 409 Conflict** (Optimistic Lock):
```json
{
  "error": "CONCURRENT_UPDATE",
  "message": "O registro foi modificado por outro usuário. Por favor, recarregue e tente novamente.",
  "status": 409,
  "timestamp": "2025-11-10T00:00:00"
}
```

**Exemplo cURL**:
```bash
curl -X PUT "http://localhost:8080/api/v1/beneficios/1" \
  -H "accept: application/json" \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Benefício Atualizado",
    "descricao": "Nova descrição",
    "valor": 1500.00,
    "ativo": true
  }'
```

---

### 6. Deletar Benefício

**DELETE** `/api/v1/beneficios/{id}`

Deleta um benefício (hard delete).

**Parâmetros**:
- `id` (path, required) - ID do benefício (Long)

**Resposta 204 No Content**: Sem corpo de resposta

**Resposta 404 Not Found**:
```json
{
  "error": "BENEFICIO_NAO_ENCONTRADO",
  "message": "Benefício com ID 999 não foi encontrado",
  "status": 404,
  "timestamp": "2025-11-10T00:00:00"
}
```

**Exemplo cURL**:
```bash
curl -X DELETE "http://localhost:8080/api/v1/beneficios/1" \
  -H "accept: */*"
```

---

### 7. Inativar Benefício

**PATCH** `/api/v1/beneficios/{id}/inativar`

Inativa um benefício (soft delete).

**Parâmetros**:
- `id` (path, required) - ID do benefício (Long)

**Resposta 204 No Content**: Sem corpo de resposta

**Resposta 404 Not Found**:
```json
{
  "error": "BENEFICIO_NAO_ENCONTRADO",
  "message": "Benefício com ID 999 não foi encontrado",
  "status": 404,
  "timestamp": "2025-11-10T00:00:00"
}
```

**Exemplo cURL**:
```bash
curl -X PATCH "http://localhost:8080/api/v1/beneficios/1/inativar" \
  -H "accept: */*"
```

---

### 8. Transferir Valores

**POST** `/api/v1/beneficios/transfer`

Transfere valor de um benefício para outro com validações e controle de concorrência.

**Request Body** (application/json):
```json
{
  "fromId": 1,
  "toId": 2,
  "amount": 100.00
}
```

**Validações**:
- `fromId`: Obrigatório, deve existir
- `toId`: Obrigatório, deve existir, diferente de fromId
- `amount`: Obrigatório, maior que 0, máximo 2 decimais

**Validações de Negócio**:
- Benefício origem deve estar ativo
- Benefício destino deve estar ativo
- Benefício origem deve ter saldo suficiente
- IDs devem ser diferentes

**Resposta 200 OK**: Sem corpo de resposta

**Resposta 400 Bad Request** (Saldo Insuficiente):
```json
{
  "error": "SALDO_INSUFICIENTE",
  "message": "Benefício ID 1 possui saldo insuficiente. Saldo atual: 50.00, Valor solicitado: 100.00",
  "status": 400,
  "timestamp": "2025-11-10T00:00:00"
}
```

**Resposta 400 Bad Request** (Benefício Inativo):
```json
{
  "error": "BENEFICIO_INATIVO",
  "message": "Benefício ID 1 está inativo e não pode realizar transferências",
  "status": 400,
  "timestamp": "2025-11-10T00:00:00"
}
```

**Resposta 400 Bad Request** (Valor Inválido):
```json
{
  "error": "VALOR_INVALIDO",
  "message": "Benefício de origem e destino devem ser diferentes",
  "status": 400,
  "timestamp": "2025-11-10T00:00:00"
}
```

**Resposta 404 Not Found**:
```json
{
  "error": "BENEFICIO_NAO_ENCONTRADO",
  "message": "Benefício com ID 999 não foi encontrado",
  "status": 404,
  "timestamp": "2025-11-10T00:00:00"
}
```

**Exemplo cURL**:
```bash
curl -X POST "http://localhost:8080/api/v1/beneficios/transfer" \
  -H "accept: */*" \
  -H "Content-Type: application/json" \
  -d '{
    "fromId": 1,
    "toId": 2,
    "amount": 100.00
  }'
```

---

## 📊 Schemas (Modelos de Dados)

### BeneficioDTO

```json
{
  "id": 1,
  "nome": "string (3-100 caracteres)",
  "descricao": "string (0-255 caracteres)",
  "valor": "number (decimal 15,2)",
  "ativo": "boolean",
  "version": "integer (long)"
}
```

**Campos**:
- `id`: Identificador único (gerado automaticamente)
- `nome`: Nome do benefício (obrigatório)
- `descricao`: Descrição detalhada (opcional)
- `valor`: Valor monetário (obrigatório, > 0)
- `ativo`: Status ativo/inativo (padrão: true)
- `version`: Versão para optimistic locking (gerado automaticamente)

### TransferenciaDTO

```json
{
  "fromId": 1,
  "toId": 2,
  "amount": 100.00
}
```

**Campos**:
- `fromId`: ID do benefício de origem (obrigatório)
- `toId`: ID do benefício de destino (obrigatório)
- `amount`: Valor a transferir (obrigatório, > 0)

### ErrorResponse

```json
{
  "error": "CODIGO_ERRO",
  "message": "Mensagem descritiva do erro",
  "status": 400,
  "timestamp": "2025-11-10T00:00:00"
}
```

**Campos**:
- `error`: Código do erro (enum)
- `message`: Mensagem descritiva
- `status`: Código HTTP
- `timestamp`: Data/hora do erro (ISO 8601)

---

## 🔒 Segurança

### Validações Implementadas

1. **Bean Validation (JSR-380)**
   - `@NotNull`, `@NotBlank`
   - `@Size`, `@DecimalMin`
   - `@Digits`

2. **Validações de Negócio**
   - Saldo suficiente
   - Benefícios ativos
   - IDs diferentes
   - Valores positivos

3. **Controle de Concorrência**
   - Pessimistic Locking (SELECT FOR UPDATE)
   - Optimistic Locking (@Version)

4. **Proteções**
   - SQL Injection (JPA/Hibernate)
   - Race Conditions (Locking)
   - Lost Updates (@Version)

---

## 📝 Códigos de Status HTTP

| Código | Descrição | Quando Ocorre |
|--------|-----------|---------------|
| **200** | OK | Operação bem-sucedida (GET, PUT) |
| **201** | Created | Recurso criado (POST) |
| **204** | No Content | Operação bem-sucedida sem retorno (DELETE, PATCH) |
| **400** | Bad Request | Validação falhou ou regra de negócio violada |
| **404** | Not Found | Recurso não encontrado |
| **409** | Conflict | Conflito de concorrência (Optimistic Lock) |
| **500** | Internal Server Error | Erro interno do servidor |

---

## 🧪 Testando com Swagger UI

### Passo a Passo

1. **Acesse**: http://localhost:8080/swagger-ui.html

2. **Explore os Endpoints**:
   - Clique em um endpoint para expandir
   - Veja os parâmetros e exemplos
   - Clique em "Try it out"

3. **Execute uma Requisição**:
   - Preencha os parâmetros
   - Clique em "Execute"
   - Veja a resposta

4. **Exemplos de Teste**:

   **a) Listar Benefícios**:
   - GET `/api/v1/beneficios`
   - Execute → Veja os 2 benefícios iniciais

   **b) Criar Benefício**:
   - POST `/api/v1/beneficios`
   - Body:
     ```json
     {
       "nome": "Teste Swagger",
       "valor": 500.00,
       "ativo": true
     }
     ```
   - Execute → Benefício criado com ID 3

   **c) Transferir**:
   - POST `/api/v1/beneficios/transfer`
   - Body:
     ```json
     {
       "fromId": 1,
       "toId": 2,
       "amount": 50.00
     }
     ```
   - Execute → Transferência realizada

---

## 📥 Exportar Especificação

### OpenAPI JSON

```bash
curl http://localhost:8080/api-docs > openapi.json
```

### OpenAPI YAML

```bash
curl http://localhost:8080/api-docs.yaml > openapi.yaml
```

### Importar no Postman

1. Abra o Postman
2. Import → Link
3. Cole: `http://localhost:8080/api-docs`
4. Import → Coleção criada automaticamente

---

## 🔗 Links Úteis

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8080/api-docs
- **H2 Console**: http://localhost:8080/h2-console
- **Health Check**: http://localhost:8080/actuator/health (se habilitado)

---

## 📚 Documentação Adicional

- **README Principal**: [../README.md](../README.md)
- **Solução Detalhada**: [SOLUCAO.md](SOLUCAO.md)
- **Qualidade de Código**: [QUALIDADE_CODIGO.md](QUALIDADE_CODIGO.md)

---

**Documentação Swagger completa e interativa!** 📡✨
