# Tutorial - Pagamentos com Adapter

Este tutorial mostra, passo a passo, como resolver a atividade de Pagamentos
usando o padrão de projeto Adapter.

## 1. Entenda o problema

O sistema de comércio eletrônico já utiliza a interface `MPay`, fornecida pelo
MercadoPapo. Depois da troca de fornecedor, o novo PayPal passou a aceitar
somente objetos compatíveis com a interface `PPay`.

As interfaces são incompatíveis:

```text
cliente existente -> MPay -> MercadoPapo
cliente novo      -> PPay -> PayPal
```

O sistema cliente não deve ser alterado para conhecer a nova API, e as
interfaces dos fornecedores não podem ser modificadas. O Adapter resolve a
incompatibilidade convertendo uma interface na outra.

## 2. Identifique os papéis do padrão

| Papel | Classe/interface neste projeto |
| --- | --- |
| Cliente esperado pelo novo fornecedor | `PPay` |
| Interface já existente | `MPay` |
| Implementação legada | `MpayImpl` |
| Adaptador | `PPayAdapter` |
| Demonstração do cliente | `TestPPay` |

O `PPayAdapter` recebe um objeto `MPay` e implementa `PPay`. Assim, qualquer
cliente que exige `PPay` pode receber o adaptador sem conhecer o objeto legado.

## 3. Entenda os arquivos-base

Os arquivos fornecidos em `pagamento.zip` já definem:

### Interface MPay

```java
String getCreditCardNo();
String getCustomerName();
String getCardExpMonth();
String getCardExpYear();
Short getCardCVVNo();
Double getAmount();
```

### Interface PPay

```java
String getCustCardNo();
String getCardOwnerName();
String getCardExpMonthDate();
Integer getCVVNo();
Double getTotalAmount();
```

`MpayImpl` é uma implementação simples de `MPay` e deve continuar sendo usada
como o objeto adaptado.

## 4. Defina o mapeamento

O Adapter deve traduzir cada operação da interface `PPay` para uma operação de
`MPay`:

| PPay | MPay | Conversão |
| --- | --- | --- |
| `getCustCardNo()` | `getCreditCardNo()` | delegação direta |
| `getCardOwnerName()` | `getCustomerName()` | delegação direta |
| `getCardExpMonthDate()` | `getCardExpMonth()` + `getCardExpYear()` | juntar como `MM/YYYY` |
| `getCVVNo()` | `getCardCVVNo()` | `Short` para `Integer` |
| `getTotalAmount()` | `getAmount()` | delegação direta |
| `setCustCardNo(...)` | `setCreditCardNo(...)` | delegação direta |
| `setCardOwnerName(...)` | `setCustomerName(...)` | delegação direta |
| `setCardExpMonthDate(...)` | `setCardExpMonth(...)` e `setCardExpYear(...)` | separar `MM/YYYY` |
| `setCVVNo(...)` | `setCardCVVNo(...)` | `Integer` para `Short` |
| `setTotalAmount(...)` | `setAmount(...)` | delegação direta |

O formato escolhido para `getCardExpMonthDate()` é `mês/ano`, por exemplo
`12/2030`. O setter deve exigir exatamente esse formato e produzir uma mensagem
clara para uma data inválida.

Para converter o CVV, valide o limite de `Short` antes de fazer o cast. Isso
evita truncar um número inválido silenciosamente.

## 5. Implemente o Adapter

Crie uma classe que implemente a interface nova e mantenha uma referência ao
objeto legado:

```java
public final class PPayAdapter implements PPay {
    private final MPay mpay;

    public PPayAdapter(MPay mpay) {
        this.mpay = mpay;
    }
}
```

Cada método de `PPay` deve chamar o método equivalente de `MPay` e fazer a
conversão necessária. O Adapter não deve duplicar os dados do cartão: ele deve
delegar para o objeto encapsulado, mantendo o comportamento atualizado.

## 6. Crie a demonstração exigida

O enunciado pede uma classe com este método:

```java
public static void testPPay(PPay pp) {
    System.out.println(pp.getCardOwnerName());
    System.out.println(pp.getCustCardNo());
    System.out.println(pp.getCardExpMonthDate());
    System.out.println(pp.getCVVNo());
    System.out.println(pp.getTotalAmount());
}
```

No `main`, crie e preencha um `MpayImpl`, adapte-o e passe o resultado para
`testPPay`:

```java
MpayImpl mercadoPapo = new MpayImpl();
mercadoPapo.setCustomerName("Ana Souza");
mercadoPapo.setCreditCardNo("4111111111111111");
mercadoPapo.setCardExpMonth("12");
mercadoPapo.setCardExpYear("2030");
mercadoPapo.setCardCVVNo((short) 123);
mercadoPapo.setAmount(249.90);

PPay paypal = new PPayAdapter(mercadoPapo);
testPPay(paypal);
```

O cliente enxerga somente `PPay`; não precisa saber que os dados estão em um
objeto `MpayImpl`.

## 7. Crie os testes

Use uma classe executável sem dependências externas para verificar:

1. todos os getters do Adapter retornam os dados do `MpayImpl`;
2. o vencimento é convertido para `MM/YYYY`;
3. o CVV é convertido de `Short` para `Integer`;
4. os setters do Adapter alteram o objeto `MPay` original;
5. o vencimento inválido gera erro explícito;
6. um CVV fora do limite de `Short` é rejeitado;
7. o método `testPPay(PPay)` aceita o Adapter normalmente.

O teste de delegação deve comprovar que o Adapter não mantém uma cópia
desatualizada:

```java
mpay.setCustomerName("Primeiro nome");
assertEquals("Primeiro nome", adapter.getCardOwnerName());

mpay.setCustomerName("Nome atualizado");
assertEquals("Nome atualizado", adapter.getCardOwnerName());
```

## 8. Compile e execute

Abra o PowerShell na raiz do repositório:

```powershell
java -version
javac -version
New-Item -ItemType Directory -Force out
$files = Get-ChildItem .\pagamento, .\test -Recurse -Filter *.java
javac --release 8 -encoding UTF-8 -d .\out $files.FullName
```

Se o `javac` for Java 8 e não reconhecer `--release`, remova essa opção.

Execute os testes:

```powershell
java -cp .\out PaymentAdapterTest
```

Execute a demonstração exigida:

```powershell
java -cp .\out TestPPay
```

## 9. Checklist de aceitação

- [ ] Os arquivos-base `MPay`, `MpayImpl` e `PPay` foram preservados.
- [ ] O Adapter implementa `PPay` e encapsula um objeto `MPay`.
- [ ] Todos os getters e setters de `PPay` foram adaptados.
- [ ] O vencimento é convertido entre `MM/YYYY` e mês/ano separados.
- [ ] O CVV é convertido com validação de faixa.
- [ ] O método `testPPay(PPay pp)` existe e imprime os cinco dados pedidos.
- [ ] O cliente de demonstração usa `PPay`, sem alterar `MPay`.
- [ ] Os testes passam e cobrem delegação e conversões.

## 10. Fluxo de Spec Driven Development

Organize a evolução em commits curtos:

1. especificação/tutorial e critérios de aceitação;
2. testes para delegação e conversões;
3. Adapter, demonstração e arquivos-base;
4. README, registro do uso da IA e exclusão de artefatos locais.

Assim, o histórico mostra o problema, os comportamentos esperados, a solução
implementada e a validação final.
