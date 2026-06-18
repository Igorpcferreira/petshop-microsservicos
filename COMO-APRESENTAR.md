# 🎤 Guia de Apresentação — Pet Shop (Sistemas Distribuídos)

Material para você **explicar o projeto com domínio** na frente do professor.
Leia uma vez, faça o roteiro da seção 4 e você cobre os 10 pontos.

---

## 1. A ideia em uma frase

> "Fiz um Pet Shop dividido em **dois microsserviços independentes**: um cuida do **cadastro de tutores e pets**, o outro cuida dos **serviços agendados** (banho, tosa, vacina). Eles têm **bancos separados** e conversam por **REST**: antes de agendar um serviço, o segundo serviço pergunta ao primeiro se o pet existe."

Decorou essa frase? Já entendeu metade da nota.

---

## 2. Por que são "microsserviços" (e não um sistema só)?

Conceito que o professor quer ouvir:

- **Independência:** cada serviço é uma aplicação Spring Boot separada, com `main()` próprio, porta própria (8081 e 8082) e **banco de dados próprio**. Posso derrubar um e o outro continua de pé.
- **Comunicação por rede (REST/HTTP):** eles não compartilham banco nem código. Quando o `ms-servicos` precisa de um dado do `ms-cadastro`, ele faz uma **chamada HTTP** — exatamente como dois sistemas diferentes fariam na vida real.
- **Baixo acoplamento:** o `ms-servicos` só conhece a *URL* e o *contrato JSON* do outro, não a implementação interna dele.

> Se perguntarem "qual a diferença para um monolito?": no monolito seria tudo um projeto só, um banco só, chamada de método direto. Aqui é projeto separado, banco separado, chamada pela rede.

---

## 3. As três camadas (Controller / Service / Repository / Model)

Vale 1,0 ponto saber explicar **a organização do código**. É sempre o mesmo fluxo:

```
Requisição HTTP
      │
      ▼
 Controller   → recebe a requisição, valida o JSON (@Valid) e devolve a resposta HTTP
      │
      ▼
  Service     → onde fica a REGRA DE NEGÓCIO (ex: "o pet precisa existir")
      │
      ▼
 Repository   → fala com o banco (JPA gera o SQL sozinho)
      │
      ▼
   Model      → a entidade (Tutor, Pet, ServicoAgendado) = tabela no banco
```

Frase pronta: *"O Controller só recebe e responde. A regra de negócio fica no Service. O Repository conversa com o banco. O Model é a tabela."*

No `ms-servicos` tem uma camada extra: o **`client/CadastroClient`**, responsável por fazer a chamada REST para o outro microsserviço.

---

## 4. Roteiro da demonstração (faça nesta ordem)

> Tenha 2 terminais e o navegador (ou Postman) abertos. Os comandos estão no README; as chamadas prontas estão no `requests.http`.

**Passo 1 — Subir os dois serviços**
Mostre os dois terminais rodando `mvn spring-boot:run`. Diga: *"São duas aplicações separadas, nas portas 8081 e 8082."*

**Passo 2 — Mostrar o Swagger** (faça TUDO por aqui)
Abra http://localhost:8081/swagger-ui.html e http://localhost:8082/swagger-ui.html.
Diga: *"Aqui está a documentação automática de todos os endpoints — esse é o item de Swagger/OpenAPI."*
> Não precisa de frontend (o PDF diz "FrontEnd opcional") nem mostrar o H2: o Swagger já testa tudo e ainda conta como a documentação dos endpoints. Use o botão "Try it out" de cada endpoint para executar as chamadas dos próximos passos.

**Passo 3 — CRUD do ms-cadastro**
- `GET /tutores` → mostra os tutores que já vêm cadastrados.
- `POST /tutores` → cria um tutor novo (mostra que voltou com `id`).
- `GET /pets` → mostra os pets.
Diga: *"CRUD completo: tenho GET, GET por id, POST, PUT e DELETE nos dois serviços."*

**Passo 4 — O coração: comunicação entre os serviços** ⭐
- `POST /servicos` com `"petId": 1` (um pet que existe).
- **Aponte na resposta:** os campos `petNome` e `tutorNome` **não foram enviados por você** — o `ms-servicos` foi buscar no `ms-cadastro`.
Diga: *"Quando agendei o serviço, o serviço 2 chamou o serviço 1 por REST para confirmar o pet e trazer o nome do pet e do tutor."*

**Passo 5 — Provar a validação distribuída** ⭐
- `POST /servicos` com `"petId": 999` (não existe).
- Resultado: `400` com a mensagem *"Pet id 999 nao existe no ms-cadastro"*.
Diga: *"Ele recusou porque consultou o outro serviço e o pet não existe lá."*

**Passo 6 — Validação de regra de negócio**
- `POST /servicos` com `"valor": -5` → `400` dizendo que o valor deve ser maior que zero.

**Passo 7 (efeito bônus) — Mostrar que são independentes**
Derrube o terminal do `ms-cadastro` (Ctrl+C) e tente `POST /servicos` de novo.
Resultado: erro avisando que o `ms-cadastro` está indisponível.
Diga: *"Como dependem da rede, eu tratei o caso do outro serviço estar fora do ar."*

---

## 5. Mapa: o que mostrar para cada ponto da nota

| Critério (nota) | Como eu provo na hora |
|---|---|
| Dois microsserviços funcionando (2,0) | Os dois terminais rodando nas portas 8081/8082 |
| CRUD completo nos dois (2,0) | GET/POST/PUT/DELETE em `/tutores`, `/pets` e `/servicos` |
| Comunicação REST (2,0) | Passo 4 e 5: `petNome`/`tutorNome` vindos do outro serviço + erro do pet 999 |
| Validações e regras (1,0) | CPF duplicado, valor > 0, data futura, pet/tutor obrigatórios |
| Organização Controller/Service/Repository/Model (1,0) | Abrir as pastas e explicar a seção 3 |
| Swagger/OpenAPI (1,0) | As duas telas do Swagger |
| Apresentação e domínio (1,0) | Seguir este roteiro com segurança |

---

## 6. Perguntas que o professor pode fazer (com a resposta)

**"Como um serviço chama o outro?"**
Pela classe `CadastroClient`, usando o `RestClient` do Spring. Ele faz um `GET http://localhost:8081/pets/{id}`. A URL fica no `application.properties` (`petshop.cadastro.url`).

**"E se o pet não existir?"**
O `ms-cadastro` responde `404`. Eu trato isso no client e devolvo um `400` com uma mensagem clara, sem salvar o agendamento.

**"Os bancos são o mesmo?"**
Não. Cada serviço tem seu próprio H2 em memória (`cadastrodb` e `servicosdb`). É a ideia de microsserviço: cada um dono dos seus dados.

**"Por que H2 e não MySQL?"**
H2 é em memória, não precisa instalar nada — ideal para a demonstração. Trocar para MySQL é só mudar a dependência e a URL no `application.properties`; a arquitetura não muda.

**"Onde fica a regra de negócio?"**
Na camada Service (`TutorService`, `PetService`, `ServicoService`). O Controller não tem regra, só recebe e responde.

**"O que é o DTO (`PetDTO`)?"**
É uma classe que copia só os campos que eu preciso da resposta do outro serviço. Assim eu não dependo da entidade interna dele.

**"Por que o `status` já vem 'AGENDADO' sem eu enviar?"**
O Service coloca um valor padrão quando o serviço é criado — é uma regra de negócio.

---

## 7. Glossário rápido (para não travar)

- **REST / endpoint:** uma URL que aceita GET/POST/PUT/DELETE e troca JSON.
- **CRUD:** Create (POST), Read (GET), Update (PUT), Delete (DELETE).
- **JPA / Repository:** o Spring transforma chamadas Java em SQL — não escrevi SQL na mão.
- **Bean Validation (`@NotBlank`, `@Positive`...):** valida o JSON automaticamente antes de chegar na regra.
- **Swagger/OpenAPI:** documentação interativa dos endpoints, gerada sozinha.

---

## 8. Entrega no GitHub (passo a passo)

O professor pede o link do GitHub. Dentro da pasta `petshop-microsservicos`:

```bash
git init
git add .
git commit -m "Pet Shop - dois microsservicos Spring Boot (Sistemas Distribuidos)"
git branch -M main
# crie um repositorio vazio no github.com e cole a URL abaixo:
git remote add origin https://github.com/SEU_USUARIO/petshop-microsservicos.git
git push -u origin main
```

> O `.gitignore` já está configurado para **não subir** a pasta `target/` (arquivos compilados).

Pronto. Boa apresentação! 🐾
