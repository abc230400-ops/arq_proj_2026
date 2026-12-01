# Trokr

O Trokr é um sistema de trocas **sem dinheiro**. As pessoas anunciam itens
(produtos, serviços ou experiências) e outras pessoas fazem propostas para
trocar por eles. Quando a troca termina, as duas ganham créditos.

## Como o sistema funciona

O sistema tem 3 partes principais:

- **Usuário:** quem usa o sistema.
- **Item:** o que o usuário anuncia. Todo item pertence a um usuário e tem uma categoria: PRODUTO, SERVICO ou EXPERIENCIA.
- **Proposta:** o pedido de troca. Ela liga um usuário ao **item que ele oferece**.
  **Não existe proposta sem item**: uma troca precisa ser sobre alguma coisa.

### O caminho de uma troca

1. Alguém cria uma **proposta** em cima de um item anunciado.
2. Outra pessoa responde com uma **contraproposta**, oferecendo o **item dela**, ligada à proposta original.
3. Quando a contraproposta é **finalizada**, a proposta original é finalizada
   junto. Por isso a troca só termina quando entra uma segunda pessoa.
4. Ao finalizar, acontecem 4 coisas:
   - os dois usuários ganham **créditos**;
   - as outras contrapropostas da mesma proposta viram **RECUSADO**;
   - o sistema grava no log o evento **TROCA_CONCLUIDA**;
   - os dois usuários são **notificados**.

### Estados

Tanto a proposta quanto a contraproposta têm 6 estados.

- **Proposta:** RASCUNHO, HOMOLOGACAO, ATIVA, NEGOCIADO, FINALIZADO, CANCELADO.
- **Contraproposta:** RASCUNHO_CONTRA, EM_ANALISE, NEGOCIADO_CONTRA,
  FINALIZADO_CONTRA, RECUSADO, CANCELADO_CONTRA.

Cada estado decide sozinho quais ações aceita. Se a ação não é permitida
naquele estado, a API devolve erro 409.

### Créditos

Cada categoria de item dá uma quantidade de créditos na finalização:

| Categoria   | Créditos |
|-------------|----------|
| PRODUTO     | 10       |
| EXPERIENCIA | 15       |
| SERVICO     | 20       |

## Tecnologias

- Java 21 e Spring Boot 4.1
- JPA/Hibernate e Lombok
- PostgreSQL (dados do negócio) e MongoDB (log de eventos)
- Docker Compose
- Swagger/OpenAPI (springdoc)

## Como rodar

Precisa só do Docker e do Docker Compose.

```bash
docker compose up --build
```

Isso sobe 3 containers: o PostgreSQL, o MongoDB e a aplicação.

- Aplicação: http://localhost:8090
- Swagger (documentação e testes): http://localhost:8090/swagger-ui.html

Para parar:

```bash
docker compose down
```

Para parar e apagar os dados do banco:

```bash
docker compose down -v
```

## Como rodar o roteiro de testes

1. Começar com banco limpo: `docker compose down -v` e depois `docker compose up --build -d`.
2. Abrir o Swagger: http://localhost:8090/swagger-ui.html e executar os casos.
3. As corridas de concorrência rodam pelo PowerShell (ver "Como demonstrar a concorrência").
4. Para a notificação, usar `/demo/notificacao/fora-do-ar` e `/no-ar`.


## Diferenças em relação ao roteiro de testes

O roteiro serviu de base, e o meu projeto tem algumas diferenças:

- **Rotas da proposta:** as transições são `PATCH /propostas/{id}/homologacao`,
  `/ativa`, `/negociado`, `/finalizado`, etc. A contraproposta é criada em
  `POST /propostas` com o `propostaAnteriorId`.
- **Campos:** o usuário tem `cidade` (obrigatória) e o item usa `nome` e `tipo`.
- **Estados:** `NEGOCIADO` e `FINALIZADO` na proposta; `FINALIZADO_CONTRA` na contraproposta.
- **Cascata:** as contrapropostas perdedoras viram `RECUSADO`.
- **Créditos:** PRODUTO 10, EXPERIENCIA 15, SERVICO 20.
- **Código de erro:** `PROPOSTA_EM_CONFLITO` (no roteiro, `PROPOSTA_ALTERADA_CONCORRENTEMENTE`).
- **Log de falha de notificação:** `NOTIFICACAO_FALHA` (no roteiro, `ERRO_SISTEMA`).
- **Sem validação** de dono do item nem de contraproposta na própria proposta.
- **Avaliações:** criadas como PENDENTE ao concluir a troca, sem endpoints.
- **404 e 405** do Spring não trazem o campo `codigo`.

## Padrões de projeto usados

- **State:** cada estado da proposta e da contraproposta é uma classe que decide quais ações aceita (`model/state`).
- **Strategy:** cada categoria de item tem sua própria regra de crédito(`strategy`).
- **Factory + Builder:** uma fábrica por categoria cria o item e valida os
  campos de cada uma (`factory`).
- **Hexagonal (porta e adaptador):** o sistema usa uma porta
  (`NotificacaoPort`) para enviar notificações, e não conhece o serviço real
  (`notificacao`).
- **Decorator:** o retry e o disjuntor são camadas que "embrulham" o envio da
  notificação, sem mudar o adaptador.

## Concorrência

Quando duas pessoas mexem ao mesmo tempo, podem acontecer 3 problemas. Cada um tem uma solução:

| Problema | Solução |
|----------|---------|
| Duas pessoas finalizam a **mesma proposta** ao mesmo tempo | `@Version` (lock otimista) na Proposta. Quem chegar primeiro finaliza, e o outro recebe **409 `PROPOSTA_EM_CONFLITO`** |
| Duas trocas diferentes dão créditos ao **mesmo usuário** e uma soma se perde | **UPDATE atômico** no saldo (`saldo = saldo + valor` feito direto no banco) |
| O log e a notificação saem mesmo quando a troca **falha e é desfeita** | Listeners com `@TransactionalEventListener(AFTER_COMMIT)`: só rodam depois que a troca foi salva de verdade |

### Como demonstrar a concorrência

**1. Ligar o atraso de demonstração.** No `application.yml`, coloca um atraso
dentro da finalização e reinicia a aplicação:

```yaml
trokr:
  demo:
    atraso-ms: 3000
```

**2. Deixar uma contraproposta em `NEGOCIADO_CONTRA`** e anotar o id dela.

**3. Rodar o script no PowerShell** (trocando o `$id` pelo id da contraproposta):

```powershell
$id = 12   # <- troque pelo id da contraproposta em NEGOCIADO_CONTRA
$url = "http://localhost:8090/propostas/$id/finalizado"

# dispara 2 requisições ao mesmo tempo
$jobs = 1..2 | ForEach-Object {
    Start-Job -ArgumentList $url -ScriptBlock {
        param($u)
        try {
            $r = Invoke-WebRequest -Uri $u -Method Patch -UseBasicParsing
            "Status: $($r.StatusCode)"
        } catch {
            "Status: $($_.Exception.Response.StatusCode.value__)"
        }
    }
}

$jobs | Wait-Job | Receive-Job
$jobs | Remove-Job
```

**4. Resultado esperado:** uma resposta `Status: 200` e outra `Status: 409`
(`PROPOSTA_EM_CONFLITO`). Quem chegou primeiro finaliza, e a outra perde a
corrida. Os créditos são dados uma vez só e o log `TROCA_CONCLUIDA` aparece uma
vez só.

**5. Depois do teste**, volta o `atraso-ms` para `0`.

## Tolerância a falhas na notificação

A notificação é um serviço externo (aqui, simulado) que pode cair. A troca não pode falhar nem ficar lenta por causa de um aviso. Por isso:

- **Retry:** se o envio falha, tenta de novo algumas vezes, esperando um pouco mais a cada tentativa.
- **Disjuntor:** se falhar muitas vezes seguidas, o disjuntor **abre** e para de tentar por um tempo. Depois deixa passar uma tentativa de teste. Se der certo,
  **fecha** e volta ao normal.
- A ordem é: retry por fora, disjuntor no meio e o adaptador no centro.
- Quando não dá para notificar, a troca continua concluída e o sistema registra no log **NOTIFICACAO_PENDENTE** ou **NOTIFICACAO_FALHA**.

### Como demonstrar

```
PATCH /demo/notificacao/fora-do-ar    (derruba o serviço simulado)
PATCH /demo/notificacao/no-ar         (volta ao normal)
```

Com o serviço fora do ar, finalize uma troca: ela termina normalmente e o log
(`GET /logs`) mostra o evento da falha de notificação.

## Erros da API

Todos os erros usam o formato **ProblemDetail** (`application/problem+json`),
com o campo `codigo`.

| Status | Código | Quando acontece |
|--------|--------|-----------------|
| 400 | `VALIDACAO`, `REQUISICAO_INVALIDA` | Dados inválidos ou JSON mal formado |
| 404 | `USUARIO_NAO_ENCONTRADO`, `ITEM_NAO_ENCONTRADO`, `PROPOSTA_NAO_ENCONTRADA` | O id não existe |
| 405 | `METODO_NAO_SUPORTADO` | Método HTTP errado para a rota |
| 409 | `PROPOSTA_TRANSICAO_INVALIDA` | Ação não permitida no estado atual |
| 409 | `PROPOSTA_EM_CONFLITO` | Duas finalizações ao mesmo tempo |
| 422 | `ITEM_DADOS_INCOMPLETOS`, `ITEM_CAMPO_INCOMPATIVEL`, `ITEM_CATEGORIA_IMUTAVEL`, `AVALIACAO_JA_REALIZADA` | Regra de negócio não respeitada |
| 500 | `ERRO_INTERNO` | Erro inesperado |

## Limitações conhecidas

- Cadastrar um usuário com **e-mail repetido** devolve 500, e o ideal seria 409.
- A proposta original **pode ser finalizada direto**, e nesse caso não gera
  créditos nem log. O caminho esperado é a contraproposta finalizar a original.
- As notificações pendentes ficam registradas no log, mas **não são reenviadas**.
- O 404 e o 405 gerados pelo próprio Spring não trazem o campo `codigo`.
- O disjuntor é um só para todo o sistema e fica na memória (volta fechado
  quando a aplicação reinicia).
- O sistema não confere se o item pertence a quem cria a proposta, nem se quem responde é uma pessoa diferente de quem criou.
- As avaliações são criadas como PENDENTE ao concluir a troca, mas ainda não há endpoints para consultá-las ou registrá-las.

## Documentação

- **Swagger:** http://localhost:8090/swagger-ui.html
- **Decisões de arquitetura (ADRs):** pasta [`docs/adr`](docs/adr)
- **Diagrama de classes:** na Wiki do GitHub