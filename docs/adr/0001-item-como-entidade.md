# 0001. Manter o Item como entidade própria ligada à Proposta

## Status
Aceito, 30/11/2026.

## Contexto
Mantive o item como entidade porque não fez sentido uma proposta estar apenas ligada ao usuário, então mantive o item e pra proposta existir é necessário ter um item criado e um usuário que pertença àquele item.

## Alternativas consideradas
Poderia ter feito a proposta ligada só aos usuários, sem item, mas não fiz porque, pra mim, fez mais sentido manter o item da forma que está hoje. Assim, se ele não “existisse” seria confuso de entender na hora de fazer o passo a passo da proposta.

## Decisão
A decisão de manter a entidade item é que o item pertence ao usuário e isso faz com que quando gere a proposta e a contra proposta seja mais fácil a visualização

## Consequências
a consequência é que gerou mais trabalho na hora de criar uma proposta, pois pra isso eu tenho que ter um usuário e um item criado pra depois por o id deles na proposta e contra proposta
