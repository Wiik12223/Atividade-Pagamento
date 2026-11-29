# Atividade - Pagamentos

Solução da atividade de Pagamentos da Lista Avaliativa II de Padrões de
Projetos Orientados a Objetos. A implementação usa o padrão Adapter para tornar
a interface legada `MPay` compatível com a interface `PPay` do novo fornecedor.

## Estrutura

- `specs/pagamentos.md`: tutorial, mapeamento das interfaces e critérios de
  aceitação.
- `pagamento/`: interfaces-base, implementação legada, Adapter e demonstração.
- `test/PaymentAdapterTest.java`: testes executáveis sem dependências externas.
- `docs/uso-ia.md`: registro do uso da IA e das decisões de implementação.

## Como executar

A solução usa somente a biblioteca padrão e é compatível com Java 8 ou
superior. Execute a partir da raiz do repositório:

```powershell
New-Item -ItemType Directory -Force out
$files = Get-ChildItem .\pagamento, .\test -Recurse -Filter *.java
javac --release 8 -encoding UTF-8 -d .\out $files.FullName
java -cp .\out PaymentAdapterTest
java -cp .\out TestPPay
```

Se o `javac` for Java 8 e não reconhecer `--release`, remova essa opção do
comando de compilação.

O teste deve terminar com:

```text
Todos os testes do Adapter de pagamentos passaram.
```

O método `TestPPay.testPPay(PPay pp)` imprime o nome, número, vencimento, CVV e
valor do pagamento através da interface `PPay`, sem alterar o cliente legado.
