# 0003. State Pattern

## Status
Aceito, 30/11/2026.

## Contexto
Como a proposta tem 6 estados e a contraproposta tambem tem 6 estados, pra não precisar usar vários if/else if em cada um dos estados, o State Pattern transforma cada estado em classe e facilita a sua ação.
 
## Alternativas consideradas
A alternativa era usar if/else if, mas ficaria inviável, por conta do tamanho que ficaria o codigo do service

## Decisão
Com o uso do State Pattern temos além da diminuição do código, temos uma organização no projeto, pois ele fica dentro do model/state/proposta ou contraproposta. Com isso temos uma maior organização e cada estado decide sozinho se aceita ou não aquela ação, pois a proposta repassa a ação pro estado atual.

## Consequências
É um pouco trabalhoso na hora de montar e escrever o código, e o fluxo fica espalhado em vários arquivos, como o PropostaService. O Bom foi a redução dos if/else if.