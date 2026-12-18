# API Inteligente de Orçamento com Spring Boot e Spring AI

> **Rascunho para revisão:** este README foi preparado como ponto de partida.
> Antes de publicar, revise o texto, ajuste com as suas palavras e confirme
> que cada trecho reflete o que você realmente executou e aprendeu.

Projeto desenvolvido a partir do desafio final da trilha de Spring Boot da
[DIO (Digital Innovation One)](https://github.com/digitalinnovationone/dio-spring-boot-learning-track),
pasta `05-spring-ai`, conduzido pelo expert Poiani. A base foi evoluída com
uma melhoria própria, descrita abaixo.

## O que o projeto faz

É uma API de orçamento comandada por voz. A pessoa usuária envia um áudio
descrevendo um gasto ou uma consulta — por exemplo, *"gastei 50 reais no
mercado"* ou *"quanto gastei com mercado em dezembro?"* — e a API:

1. Recebe o arquivo de áudio;
2. Transcreve o áudio para texto (speech-to-text);
3. Usa um modelo de linguagem para entender a intenção do comando;
4. Executa uma função real da aplicação via **Tool Calling** (criar uma
   transação, listar transações por categoria ou resumir os gastos do mês);
5. Persiste/consulta os dados no banco;
6. Gera a resposta final também em áudio (text-to-speech).

Além do fluxo por voz, a API expõe endpoints REST para criar e consultar
transações diretamente.

## Arquitetura

O projeto segue uma organização em camadas, para a IA não acessar o banco
diretamente e sim passar pelas regras da aplicação:

- `domain` — modelo de domínio (`Transaction`, `Category`, `TransactionId`)
  e o contrato do repositório;
- `application` — casos de uso usados tanto pelos endpoints REST quanto
  pelas ferramentas de Tool Calling (`@Tool`);
- `infrastructure` — adaptadores HTTP (controllers), persistência JPA e a
  integração com o Spring AI.

## Tecnologias utilizadas

- Java (toolchain definida no `build.gradle` do projeto base);
- Spring Boot e Spring Web;
- Spring AI (`ChatClient`, Tool Calling, `TranscriptionModel`,
  `TextToSpeechModel`) com modelos da OpenAI;
- Spring Data JPA + MySQL (via Docker Compose);
- Gradle;
- JUnit 5 nos testes unitários.

## Como executar

Pré-requisitos: JDK compatível com o `build.gradle`, Docker (para o MySQL
do `compose.yml`) e uma chave de API da OpenAI.

Configure a sua chave como variável de ambiente — **nunca** coloque a chave
no código nem faça commit dela:

```bash
export OPENAI_API_KEY="sua-chave-aqui"
```

Suba a aplicação e rode os testes:

```bash
./gradlew bootRun
./gradlew test
```

Os testes unitários da melhoria não dependem da OpenAI:

```bash
./gradlew test --tests "dio.budgeting.application.*"
```

## Melhoria implementada

A partir do projeto base, implementei duas evoluções relacionadas:

### 1. Resumo de gastos por categoria no mês

Nova ferramenta de Tool Calling, `summarize-category-spending`, no caso de
uso `SummarizeCategorySpendingUseCase` (camada `application`). Ela recebe
categoria, ano e mês, consulta as transações daquele período e retorna a
quantidade de transações e o total gasto (em centavos e em reais).

Como o modelo original não guardava a data da transação, adicionei o campo
`createdAt` ao domínio e à entidade JPA, e uma consulta por categoria e
período no repositório. O mesmo caso de uso também está exposto em REST:

```bash
curl "http://localhost:8080/transactions/GROCERIES/summary?year=2026&month=12"
```

Exemplo de resposta:

```json
{
  "category": "GROCERIES",
  "year": 2026,
  "month": 12,
  "transactionCount": 2,
  "totalAmountInCents": 7550,
  "totalValue": 75.5
}
```

Por voz, o comando equivalente seria: *"Quanto gastei com mercado em
dezembro de 2026?"*

### 2. Validações antes de salvar uma transação

A entidade de domínio `Transaction` passou a validar os dados na criação:
descrição obrigatória (sem espaços sobrando), valor maior que zero e
categoria obrigatória. Assim, nem o endpoint REST nem a ferramenta de IA
conseguem persistir uma transação inválida — a regra fica no domínio, e não
espalhada pelos controllers. Entradas inválidas retornam HTTP 400 no REST.

## Como testar o fluxo principal

Criar uma transação via REST (valor em centavos):

```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{"description":"Mercado","category":"GROCERIES","amount":5000}'
```

Listar transações de uma categoria:

```bash
curl http://localhost:8080/transactions/GROCERIES
```

Resumo do mês:

```bash
curl "http://localhost:8080/transactions/GROCERIES/summary?year=2026&month=12"
```

Enviar um comando de voz (retorna um MP3 com a resposta):

```bash
curl -X POST http://localhost:8080/transactions/ai \
  -F "file=@comando.m4a" \
  --output resposta.mp3
```

Exemplos de comandos de voz:

- *"Gastei 50 reais no mercado."*
- *"Paguei 30 reais na farmácia."*
- *"Quais foram meus gastos com mercado?"*
- *"Quanto gastei com mercado em dezembro de 2026?"*

## O que aprendi

> Rascunho em primeira pessoa — revise e reescreva com as suas palavras,
> contando o que você de fato estudou, testou e entendeu.

Neste desafio, aprendi como conectar inteligência artificial a uma
aplicação real sem perder a organização do código. Entendi que o modelo de
linguagem não deve acessar o banco diretamente: ele escolhe entre as
ferramentas (`@Tool`) que a aplicação expõe, e quem executa a regra de
negócio é o caso de uso. Também aprendi o fluxo completo de áudio —
transcrição, interpretação, execução e resposta em voz — e como uma
melhoria pequena, como o resumo mensal por categoria, exige pensar em todas
as camadas: domínio, caso de uso, repositório, endpoint e testes. As
validações no domínio me mostraram a importância de proteger as regras em um
único lugar, válido tanto para a API REST quanto para a IA.

## Créditos

Projeto base: trilha de Spring Boot da DIO, módulo `05-spring-ai`
(https://github.com/digitalinnovationone/dio-spring-boot-learning-track),
com aulas do expert Poiani. A melhoria de resumo mensal, as validações, os
testes unitários e este README são a evolução feita sobre essa base.
