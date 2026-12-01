# 0002. Utilizar o @Version (lock otimista)

## Status
Aceito, 30/11/2026.

## Contexto
Quando duas pessoas estão finalizando a mesma proposta podia ser finalizada duas vezes, e os créditos podiam ser dados em dobro e isso traz uma inconsistência para o sistema. Por isso, foi utilizado o @Version para resolver esse problema de concorrência.
 
## Alternativas consideradas
Poderia ter usado o @Lock para resolver a concorrência, porém ele iria criar uma fila de espera em toda finalização. Por isso, utilizei o @Version porque ele não irá travar a cada finalização.

## Decisão
A decisão de manter o @Version é que com ele o código fica mais consistente e não gera filas desnecessárias a cada finalização.

## Consequências
A consequência é que quem perde na concorrência recebe o erro 409 e precisa tentar de novo, por mais que não tenha feito nada de errado, mas ele terminou a sua finalização depois. 
