public final class PaymentAdapterTest {
    private PaymentAdapterTest() {
    }

    public static void main(String[] args) {
        testaGettersEConversoes();
        testaSettersDelegamParaMPay();
        testaAdapterRefleteAlteracoesDoObjetoOriginal();
        testaDataDeVencimentoInvalida();
        testaCVVForaDaFaixaDeShort();
        testaClienteExigidoPeloEnunciado();
        System.out.println("Todos os testes do Adapter de pagamentos passaram.");
    }

    private static void testaGettersEConversoes() {
        MpayImpl mpay = pagamentoDeExemplo();
        PPay adapter = new PPayAdapter(mpay);

        assertEquals("Ana Souza", adapter.getCardOwnerName(), "nome do titular");
        assertEquals("4111111111111111", adapter.getCustCardNo(), "número do cartão");
        assertEquals("12/2030", adapter.getCardExpMonthDate(), "data de vencimento");
        assertEquals(Integer.valueOf(123), adapter.getCVVNo(), "CVV convertido");
        assertEquals(Double.valueOf(249.90), adapter.getTotalAmount(), "valor total");
    }

    private static void testaSettersDelegamParaMPay() {
        MpayImpl mpay = new MpayImpl();
        PPay adapter = new PPayAdapter(mpay);

        adapter.setCardOwnerName("Bruno Lima");
        adapter.setCustCardNo("5555555555554444");
        adapter.setCardExpMonthDate("08/2031");
        adapter.setCVVNo(321);
        adapter.setTotalAmount(99.50);

        assertEquals("Bruno Lima", mpay.getCustomerName(), "setter do nome");
        assertEquals("5555555555554444", mpay.getCreditCardNo(), "setter do cartão");
        assertEquals("08", mpay.getCardExpMonth(), "setter do mês");
        assertEquals("2031", mpay.getCardExpYear(), "setter do ano");
        assertEquals(Short.valueOf((short) 321), mpay.getCardCVVNo(), "setter do CVV");
        assertEquals(Double.valueOf(99.50), mpay.getAmount(), "setter do valor");
    }

    private static void testaAdapterRefleteAlteracoesDoObjetoOriginal() {
        MpayImpl mpay = pagamentoDeExemplo();
        PPay adapter = new PPayAdapter(mpay);

        mpay.setCustomerName("Nome atualizado");
        mpay.setAmount(10.00);

        assertEquals("Nome atualizado", adapter.getCardOwnerName(), "delegação viva do nome");
        assertEquals(Double.valueOf(10.00), adapter.getTotalAmount(), "delegação viva do valor");
    }

    private static void testaDataDeVencimentoInvalida() {
        PPay adapter = new PPayAdapter(new MpayImpl());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adapter.setCardExpMonthDate("2030-12"),
                "data inválida");

        assertTrue(exception.getMessage().contains("MM/YYYY"), "mensagem da data inválida");
    }

    private static void testaCVVForaDaFaixaDeShort() {
        PPay adapter = new PPayAdapter(new MpayImpl());

        assertThrows(
                IllegalArgumentException.class,
                () -> adapter.setCVVNo(Integer.MAX_VALUE),
                "CVV fora da faixa de Short");
    }

    private static void testaClienteExigidoPeloEnunciado() {
        PPay adapter = new PPayAdapter(pagamentoDeExemplo());
        TestPPay.testPPay(adapter);
    }

    private static MpayImpl pagamentoDeExemplo() {
        MpayImpl mpay = new MpayImpl();
        mpay.setCustomerName("Ana Souza");
        mpay.setCreditCardNo("4111111111111111");
        mpay.setCardExpMonth("12");
        mpay.setCardExpYear("2030");
        mpay.setCardCVVNo((short) 123);
        mpay.setAmount(249.90);
        return mpay;
    }

    private static void assertTrue(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError("Esperado verdadeiro: " + description);
        }
    }

    private static void assertEquals(Object expected, Object actual, String description) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(
                    description + " - esperado: " + expected + ", atual: " + actual);
        }
    }

    private static <T extends Throwable> T assertThrows(
            Class<T> type,
            ThrowingRunnable action,
            String description) {
        try {
            action.run();
        } catch (Throwable exception) {
            if (type.isInstance(exception)) {
                return type.cast(exception);
            }
            throw new AssertionError(
                    description + " - tipo inesperado: " + exception.getClass().getName(),
                    exception);
        }
        throw new AssertionError(description + " - nenhuma exceção foi lançada");
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run();
    }
}
