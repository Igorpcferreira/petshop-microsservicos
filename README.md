# Pet Shop - Sistema Distribuído com 2 Microsserviços

Trabalho Prático de Sistemas Distribuídos - API REST com Spring Boot.

**Aluno:** Igor Pinto de Castro Ferreira
**Tema:** Pet Shop - gerenciamento de serviços agendados para pets.

---

## 1. Tema do sistema

Sistema de um **Pet Shop** dividido em dois microsserviços independentes que se comunicam por REST:

| Microsserviço | Responsabilidade | Entidades | Porta |
|---|---|---|---|
| **ms-cadastro** | Cadastro da entidade principal | `Tutor` e `Pet` | **8081** |
| **ms-servicos** | Cadastro da entidade agendada | `ServicoAgendado` | **8082** |

A regra central: **antes de agendar um serviço**, o `ms-servicos` consulta o `ms-cadastro` via REST para confirmar que o **pet existe** e para buscar o nome do pet e do tutor.

---

## 2. Arquitetura

```
   ┌──────────────────────────┐         GET /pets/{id}          ┌──────────────────────────┐
   │       ms-servicos         │  ───────────────────────────▶  │       ms-cadastro         │
   │       (porta 8082)        │         GET /tutores/{id}       │       (porta 8081)        │
   │                           │  ◀───────────────────────────  │                           │
   │  ServicoAgendado (CRUD)   │      dados do pet/tutor         │  Tutor (CRUD)             │
   │  Banco H2 próprio         │                                 │  Pet (CRUD)               │
   └──────────────────────────┘                                 │  Banco H2 próprio         │
                                                                 └──────────────────────────┘
```

Cada microsserviço tem **seu próprio banco H2 em memória** (bancos separados = independência real).

---

## 3. Tecnologias

- Java 21 + Spring Boot 3.3.5
- Spring Web (REST) · Spring Data JPA · Bean Validation
- Banco H2 (em memória)
- `RestClient` para comunicação entre serviços
- Swagger / OpenAPI (springdoc) para documentação

---

## 4. Como executar

> Pré-requisitos: Java 21+ e Maven instalados.

Abra **dois terminais** (a ordem importa: suba o `ms-cadastro` primeiro).

**Terminal 1 - ms-cadastro (8081):**
```bash
cd ms-cadastro
mvn spring-boot:run
```

**Terminal 2 - ms-servicos (8082):**
```bash
cd ms-servicos
mvn spring-boot:run
```

O `ms-cadastro` já sobe com **dados de exemplo** (2 tutores e 3 pets) para facilitar a demonstração.

### Links úteis (depois de subir)

| Recurso | URL |
|---|---|
| Swagger ms-cadastro | http://localhost:8081/swagger-ui.html |
| Swagger ms-servicos | http://localhost:8082/swagger-ui.html |
| Console H2 ms-cadastro | http://localhost:8081/h2-console (JDBC: `jdbc:h2:mem:cadastrodb`) |
| Console H2 ms-servicos | http://localhost:8082/h2-console (JDBC: `jdbc:h2:mem:servicosdb`) |

---

## 5. Endpoints principais

### ms-cadastro (8081)

**Tutores** - `/tutores`
| Método | Rota | Descrição |
|---|---|---|
| GET | `/tutores` | Lista todos |
| GET | `/tutores/{id}` | Busca por id |
| POST | `/tutores` | Cadastra |
| PUT | `/tutores/{id}` | Atualiza |
| DELETE | `/tutores/{id}` | Remove |

**Pets** - `/pets` (mesmos 5 métodos do CRUD)

### ms-servicos (8082)

**Serviços** - `/servicos` (mesmos 5 métodos do CRUD)

---

## 6. Exemplo de comunicação entre os serviços

Ao fazer `POST /servicos`, o `ms-servicos` chama o `ms-cadastro` para validar o `petId`.

**Requisição (para o ms-servicos, porta 8082):**
```json
POST http://localhost:8082/servicos
{
  "tipo": "BANHO",
  "descricao": "Banho e tosa higiênica",
  "dataHora": "2026-12-20T10:00:00",
  "valor": 80.00,
  "petId": 1
}
```

**Resposta (201 Created)** - repare que `petNome` e `tutorNome` vieram do `ms-cadastro`:
```json
{
  "id": 1,
  "tipo": "BANHO",
  "descricao": "Banho e tosa higiênica",
  "dataHora": "2026-12-20T10:00:00",
  "status": "AGENDADO",
  "valor": 80.00,
  "petId": 1,
  "petNome": "Rex",
  "tutorNome": "Igor Ferreira"
}
```

**Se o pet não existir** (`petId` inexistente), o `ms-servicos` recusa com `400 Bad Request`:
```json
{
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Pet id 999 nao existe no ms-cadastro. Cadastre o pet antes de agendar."
}
```

> Há um arquivo [`requests.http`](requests.http) com todas as chamadas prontas para testar no VS Code (extensão REST Client) ou copiar para o Postman/Insomnia.

---

## 7. Validações e regras de negócio

| Onde | Regra |
|---|---|
| ms-cadastro | Tutor exige `nome` e `cpf`; e-mail validado; **CPF não pode duplicar** |
| ms-cadastro | Pet exige `nome`, `especie` e `tutorId`; **o tutor precisa existir** |
| ms-servicos | Serviço exige `tipo`, `dataHora` (**futura**), `valor` (**> 0**) e `petId` |
| ms-servicos | **O pet precisa existir no ms-cadastro** (validação via REST) |

---

## 8. Estrutura do código (Controller / Service / Repository / Model)

```
petshop-microsservicos/
├── ms-cadastro/   (8081)
│   └── src/main/java/com/petshop/cadastro/
│       ├── controller/   TutorController, PetController
│       ├── service/      TutorService, PetService
│       ├── repository/   TutorRepository, PetRepository
│       ├── model/        Tutor, Pet
│       ├── exception/    tratamento global de erros
│       └── config/       OpenAPI (Swagger)
└── ms-servicos/   (8082)
    └── src/main/java/com/petshop/servicos/
        ├── controller/   ServicoController
        ├── service/      ServicoService
        ├── repository/   ServicoRepository
        ├── model/        ServicoAgendado, TipoServico, StatusServico
        ├── client/       CadastroClient (comunicação REST com o 8081)
        ├── exception/    tratamento global de erros
        └── config/       OpenAPI (Swagger)
```
