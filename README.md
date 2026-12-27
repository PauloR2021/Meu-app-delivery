# 🍔 AI Delivery — Delivery inteligente com Java e Angular


<p align="center">
  <img src="https://img.shields.io/static/v1?label=Java&message=21&color=ED8B00&style=for-the-badge&logo=openjdk&logoColor=white" alt="Java"/>
  <img src="https://img.shields.io/static/v1?label=Spring%20Boot&message=4.2.0&color=6DB33F&style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/static/v1?label=Spring%20AI&message=2.1.0&color=6DB33F&style=for-the-badge&logo=spring&logoColor=white" alt="Spring AI"/>
  <img src="https://img.shields.io/badge/Angular-DD0031?style=for-the-badge&logo=angular&logoColor=white" alt="Angular"/>
  <img src="https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL"/>
  <img src="https://img.shields.io/badge/Ollama-000000?style=for-the-badge&logo=ollama&logoColor=white" alt="Ollama"/>
  <img src="https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white" alt="Gradle"/>
  <img src="https://img.shields.io/badge/TypeScript-3178C6?style=for-the-badge&logo=typescript&logoColor=white" alt="TypeScript"/>
  <img src="https://img.shields.io/badge/Hibernate-59666C?style=for-the-badge&logo=hibernate&logoColor=white" alt="Hibernate"/>
  <img src="https://img.shields.io/badge/Flyway-CC0200?style=for-the-badge&logo=flyway&logoColor=white" alt="Flyway"/>
</p>


## 📖 Sobre o projeto

O **AI Delivery** é uma aplicação full stack de delivery de lanches que integra um cardápio digital, gerenciamento de sacola, registro de pedidos e um assistente virtual baseado em inteligência artificial generativa.

O projeto explora a integração de modelos de linguagem locais com aplicações Java, permitindo que o cliente interaja com o sistema por linguagem natural. Por meio do **Tool Calling**, o agente consulta dados reais do cardápio e executa operações de negócio, enquanto o back-end permanece responsável pelas validações e pelos cálculos financeiros.

A aplicação utiliza Spring Boot no back-end, Angular no front-end, PostgreSQL para persistência e Ollama para execução local do modelo Qwen3.

## ✨ Funcionalidades

- Consulta de cardápio, preços e disponibilidade de produtos.

- Gerenciamento de sacola com inclusão e redução de quantidades.

- Cálculo de subtotais, taxa de entrega e valor total no back-end.

- Seleção entre entrega e retirada no estabelecimento.

- Registro de pedidos e seus itens no PostgreSQL.

- Assistente virtual integrado às operações da aplicação.

- Consulta de produtos e inclusão de itens por linguagem natural.

- Respostas progressivas via streaming SSE.

- Interface responsiva com Angular Signals.

- Memória de conversação por sessão com Spring AI e JDBC (em integração e validação).

## 🤖 Inteligência artificial aplicada ao negócio

O agente utiliza Spring AI para conectar o modelo local às ferramentas Java. O modelo interpreta a solicitação, mas os serviços da aplicação executam as operações e validam os dados.

| Ferramenta | Responsabilidade |
| - | - |
| `listarLanchesDisponiveis` | Consultar produtos disponíveis e seus preços |
| Consulta por nome, preço e menor preço | Auxiliar na escolha de produtos |
| `adicionarVariosLanchesSacola` | Adicionar múltiplos itens em uma operação |
| `consultarSacola` | Recuperar quantidades e valores atuais |
| `finalizarPedido` | Preparar o resumo para confirmação pelo cliente |

### Exemplo de interação

> **Cliente:** Adicione 1 X-Salada e 2 X-Burguer à minha sacola.
>
> **Assistente:** Foram adicionados 1 X-Salada e 2 X-Burguer. Total: R$ 58,00.

Exemplo considerando uma sacola vazia e retirada no estabelecimento.

A confirmação do pedido ocorre na interface da aplicação. A ferramenta de IA que prepara o resumo não substitui o registro efetivo do pedido.

### Memória e streaming

A integração com a Session API do Spring AI 2.1.0 utiliza o UUID da sacola como identificador de conversa. O objetivo é permitir interações contextuais, como responder “Sim” após uma oferta de inclusão de produto. Essa funcionalidade está em validação.

O streaming utiliza Reactor e Server-Sent Events (SSE), permitindo exibir fragmentos da resposta conforme são gerados, sem aguardar toda a resposta do modelo.

## 🏗️ Arquitetura

```mermaid
flowchart TD
    U[Cliente] --> A[Angular - Signals e HttpClient / Fetch]
    A -->|REST e SSE| C[Spring MVC - Controllers]
    C --> S[Serviços e regras de negócio]
    C --> G[AgenteService - Spring AI]
    G <-->|Inferência local| O[Ollama - Qwen3]
    G -->|Tool Calling| T[LancheTools]
    T --> S
    G --> M[Session API - JDBC]
    M --> P[(PostgreSQL)]
    S --> R[JPA / JDBC]
    R --> P
```

O diagrama representa a arquitetura atual e a integração de memória em desenvolvimento. A sacola é mantida temporariamente em memória no back-end; produtos e pedidos são persistidos no banco.

## 🛠️ Tecnologias

| Camada | Tecnologias |
| - | - |
| Back-end | Java 21, Spring Boot 4.2.0, Spring MVC |
| Inteligência artificial | Spring AI 2.1.0, Ollama, Qwen3 1.7B, Tool Calling, Session API |
| Front-end | Angular, TypeScript, Signals, RxJS, HTML, CSS |
| Persistência | PostgreSQL, Spring Data JPA, Hibernate, JDBC |
| Migrations | Flyway |
| Streaming | Project Reactor, Flux, SSE |
| Validação | Jakarta Bean Validation |
| Build | Gradle, Spring Dependency Management 1.1.7 |
| Testes | JUnit Platform e starters de teste do Spring Boot |
| Produtividade | Lombok, Spring Boot DevTools |

## 📁 Organização do projeto

Estrutura lógica simplificada do back-end:

```text
src/main/java/com/paulo/api_delivery/
├── config/       # Configurações da aplicação
├── controller/   # Endpoints REST e SSE
├── dto/          # Contratos de entrada e saída
├── entity/       # Entidades persistentes
├── enums/        # Tipos e estados de negócio
├── repository/   # Acesso aos dados
├── service/      # Regras de negócio e integração com IA
└── tools/        # Ferramentas disponibilizadas ao agente

src/main/resources/
├── application.properties
└── db/migration/ # Migrations Flyway
```

O front-end é organizado em componentes, páginas, models e services, com gerenciamento reativo do estado da sacola.

## 🔌 API REST

URL base local: `http://localhost:8080`

| Método | Endpoint | Descrição |
| - | - | - |
| GET | `/api/lanches` | Listar lanches |
| GET | `/api/lanches/{id}` | Buscar lanche por ID |
| GET | `/api/sacola/{sacolaId}` | Consultar sacola |
| POST | `/api/sacola/{sacolaId}/adicionar` | Adicionar itens |
| PATCH | `/api/sacola/{sacolaId}/diminuir/{lancheId}` | Diminuir quantidade |
| PATCH | `/api/sacola/{sacolaId}/tipo-entrega` | Selecionar entrega ou retirada |
| POST | `/api/sacola/{sacolaId}/finalizar` | Registrar pedido |
| POST | `/api/agente/chat` | Conversar com a IA |
| POST | `/api/agente/chat/stream` | Conversar com streaming SSE |

### Adicionar itens à sacola

`POST /api/sacola/{sacolaId}/adicionar`

```json
[
  { "nome": "X-Salada", "quantidade": 1 },
  { "nome": "X-Burguer", "quantidade": 2 }
]
```

### Conversar com o agente

`POST /api/agente/chat`

```json
{
  "mensagem": "Qual é o lanche mais barato?",
  "sacolaId": "550e8400-e29b-41d4-a716-446655440000"
}
```

### Testar streaming pelo terminal

```bash
curl -N http://localhost:8080/api/agente/chat/stream \
  -H 'Content-Type: application/json' \
  -H 'Accept: text/event-stream' \
  -d '{"mensagem":"Quais lanches estão disponíveis?","sacolaId":"550e8400-e29b-41d4-a716-446655440000"}'
```

### Selecionar tipo de entrega

`PATCH /api/sacola/{sacolaId}/tipo-entrega`

```json
{ "tipoEntrega": "ENTREGA" }
```

### Finalizar pedido

`POST /api/sacola/{sacolaId}/finalizar`

```json
{ "enderecoEntrega": "Rua Exemplo, 123" }
```

Para retirada, o endereço pode ser nulo. Utilize um UUID novo para cada nova sacola e o mesmo UUID durante a conversa e a compra.

## 🚀 Executando localmente

### Pré-requisitos

- JDK 21

- PostgreSQL em execução

- Ollama instalado

- Node.js e npm compatíveis com a versão do Angular do projeto

- Git

Clone o repositório pelo GitHub e abra os diretórios correspondentes ao back-end e ao front-end.

### 1. Modelo de IA

```bash
ollama pull qwen3:1.7b
```

Caso o serviço ainda não esteja em execução:

```bash
ollama serve
```

O Ollama deve estar acessível em `http://localhost:11434`.

### 2. Banco de dados

Crie um banco PostgreSQL para a aplicação. Exemplo no `psql`:

```sql
CREATE DATABASE api_delivery;
```

Exemplo de configuração local em `application.properties` (ajuste ao ambiente e às migrations existentes):

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/api_delivery}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=validate
spring.flyway.enabled=true

spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=qwen3:1.7b
spring.ai.ollama.chat.options.temperature=0.1
spring.ai.ollama.chat.options.num-ctx=4096
spring.mvc.async.request-timeout=120000
```

Configure a senha por variável de ambiente, sem publicar credenciais no GitHub. A integração JDBC de sessões também exige o schema correspondente à versão do Spring AI; configure sua inicialização ou migration antes de utilizá-la.

### 3. Back-end

No diretório que contém o `build.gradle`:

```bash
./gradlew bootRun
```

No Windows, utilize `gradlew.bat bootRun`.

### 4. Front-end

No diretório que contém o `package.json` do Angular:

```bash
npm install
npx ng serve
```

Acesse `http://localhost:4200`. Configure o CORS do back-end para permitir essa origem durante o desenvolvimento.

## 🧪 Testes

Execute os testes Java com:

```bash
./gradlew test
```

Cenários importantes para validação:

- Consulta de produtos disponíveis e por faixa de preço.

- Inclusão de múltiplos itens e rejeição de quantidades inválidas.

- Cálculo de subtotal, taxa de entrega e total.

- Registro de pedidos e validação do endereço de entrega.

- Isolamento de sacolas e sessões de conversação.

- Streaming, cancelamento e tratamento de erros.

- Confirmações contextuais e prevenção de chamadas repetidas de ferramentas.

A lista representa cenários de validação, não uma declaração de cobertura automatizada concluída.

## 🔒 Boas práticas e limitações atuais

- Validações e cálculos monetários centralizados no back-end, utilizando `BigDecimal`.

- DTOs para separar contratos da API e entidades.

- Migrations versionadas com Flyway.

- Modelo local, sem necessidade de enviar prompts a um provedor externo de IA nesta configuração.

- A sacola em memória é perdida quando a aplicação reinicia.

- A memória de sessão e a prevenção de loops do agente ainda precisam de validação.

- O UUID da sacola não substitui autenticação e autorização.

- Cancelar o streaming não desfaz operações de negócio já executadas.

## 🗺️ Roadmap

- [x] API REST de cardápio

- [x] Interface Angular

- [x] Gerenciamento de sacola

- [x] Entrega e retirada

- [x] Registro de pedidos

- [x] Integração Spring AI com Ollama

- [x] Tool Calling

- [x] Streaming SSE

- [ ] Concluir validação da memória persistente de conversação

- [ ] Limitar chamadas de ferramentas e prevenir inclusões duplicadas

- [ ] Persistir sacolas e aprimorar controle de concorrência

- [ ] Autenticação e autorização com Spring Security

- [ ] Painel administrativo e acompanhamento de pedidos

- [ ] Integração com pagamentos

- [ ] Docker Compose e CI/CD

- [ ] Ampliar testes automatizados

## 🎯 Objetivos de aprendizado

Este projeto foi desenvolvido para aprofundar conhecimentos em engenharia de software, desenvolvimento full stack, arquitetura de APIs REST, persistência relacional, integração de modelos de linguagem, programação reativa e agentes de IA conectados a regras de negócio reais.

## 👨‍💻 Autor

**Paulo Ricardo Soares da Trindade**

Desenvolvimento de software com Java, Spring Boot, Angular e Inteligência Artificial.

---

Projeto de portfólio e estudo, em evolução contínua.
