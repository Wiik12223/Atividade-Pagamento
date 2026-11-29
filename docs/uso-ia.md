# Registro do uso de IA

O enunciado exige que a utilização de IA e os ajustes realizados sejam
documentados. Este arquivo resume o processo aplicado nesta atividade.

## Prompt utilizado

> Seguindo a mesma fórmula das atividades anteriores, leia as instruções do
> PDF e implemente a atividade de Pagamentos usando Spec Driven Development,
> com commits organizados por etapa.

## Etapas aplicadas

1. Ler a seção “Pagamentos” do PDF e examinar os arquivos-base `MPay`,
   `MpayImpl` e `PPay`.
2. Transformar as regras em uma especificação/tutorial e em critérios de
   aceitação.
3. Criar testes para delegação, conversão e validação.
4. Implementar o Adapter e a classe de demonstração exigida.
5. Compilar, executar os testes e conferir a saída do método `testPPay`.

## Decisões e ajustes

- O `PPayAdapter` usa composição: recebe um `MPay` no construtor e delega as
  operações sem copiar o estado do pagamento.
- O vencimento é exposto em `MM/YYYY` e dividido novamente em mês e ano no
  setter, documentando a conversão entre as APIs incompatíveis.
- O CVV é convertido de `Short` para `Integer` na leitura e validado antes da
  conversão inversa, evitando truncamento silencioso.
- O Adapter rejeita datas fora do formato `MM/YYYY` e meses fora de `01` a `12`.
- Os arquivos-base foram preservados e o cliente trabalha apenas com `PPay`,
  demonstrando que o código existente não precisa conhecer o fornecedor novo.
- A solução foi mantida compatível com Java 8 e não usa bibliotecas externas.

## Resultado validado

- Todos os getters e setters de `PPay` foram adaptados.
- Os testes verificaram a delegação ao objeto `MPay` original.
- O método `testPPay(PPay pp)` existe com a assinatura solicitada e imprime os
  cinco dados do pagamento.
- O PDF e os artefatos de compilação ficam fora do repositório por meio do
  `.gitignore`.
