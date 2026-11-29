public final class TestPPay {
    private TestPPay() {
    }

    public static void testPPay(PPay pp) {
        System.out.println(pp.getCardOwnerName());
        System.out.println(pp.getCustCardNo());
        System.out.println(pp.getCardExpMonthDate());
        System.out.println(pp.getCVVNo());
        System.out.println(pp.getTotalAmount());
    }

    public static void main(String[] args) {
        MpayImpl mercadoPapo = new MpayImpl();
        mercadoPapo.setCustomerName("Ana Souza");
        mercadoPapo.setCreditCardNo("4111111111111111");
        mercadoPapo.setCardExpMonth("12");
        mercadoPapo.setCardExpYear("2030");
        mercadoPapo.setCardCVVNo((short) 123);
        mercadoPapo.setAmount(249.90);

        PPay paypal = new PPayAdapter(mercadoPapo);
        testPPay(paypal);
    }
}
