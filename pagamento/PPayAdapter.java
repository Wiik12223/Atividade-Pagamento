import java.util.Objects;

/**
 * Adapta a API legada MPay para a interface esperada pelo PayPal, PPay.
 */
public final class PPayAdapter implements PPay {
    private final MPay mpay;

    public PPayAdapter(MPay mpay) {
        this.mpay = Objects.requireNonNull(mpay, "O objeto MPay não pode ser nulo");
    }

    @Override
    public String getCustCardNo() {
        return mpay.getCreditCardNo();
    }

    @Override
    public String getCardOwnerName() {
        return mpay.getCustomerName();
    }

    @Override
    public String getCardExpMonthDate() {
        String month = mpay.getCardExpMonth();
        String year = mpay.getCardExpYear();
        if (month == null && year == null) {
            return null;
        }
        if (month == null || year == null) {
            throw new IllegalStateException("Mês e ano do cartão devem ser informados juntos");
        }
        return month + "/" + year;
    }

    @Override
    public Integer getCVVNo() {
        Short cvv = mpay.getCardCVVNo();
        return cvv == null ? null : cvv.intValue();
    }

    @Override
    public Double getTotalAmount() {
        return mpay.getAmount();
    }

    @Override
    public void setCustCardNo(String custCardNo) {
        mpay.setCreditCardNo(custCardNo);
    }

    @Override
    public void setCardOwnerName(String cardOwnerName) {
        mpay.setCustomerName(cardOwnerName);
    }

    @Override
    public void setCardExpMonthDate(String cardExpMonthDate) {
        String[] parts = splitExpirationDate(cardExpMonthDate);
        mpay.setCardExpMonth(parts[0]);
        mpay.setCardExpYear(parts[1]);
    }

    @Override
    public void setCVVNo(Integer cvvNo) {
        if (cvvNo == null) {
            mpay.setCardCVVNo(null);
            return;
        }
        if (cvvNo < Short.MIN_VALUE || cvvNo > Short.MAX_VALUE) {
            throw new IllegalArgumentException("CVV fora da faixa suportada por Short");
        }
        mpay.setCardCVVNo(cvvNo.shortValue());
    }

    @Override
    public void setTotalAmount(Double totalAmount) {
        mpay.setAmount(totalAmount);
    }

    private static String[] splitExpirationDate(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Data de vencimento não pode ser nula; use MM/YYYY");
        }

        String[] parts = value.split("/", -1);
        if (parts.length != 2
                || !parts[0].matches("\\d{2}")
                || !parts[1].matches("\\d{4}")) {
            throw new IllegalArgumentException(
                    "Data de vencimento inválida: use o formato MM/YYYY");
        }

        int month = Integer.parseInt(parts[0]);
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Mês de vencimento deve estar entre 01 e 12");
        }
        return parts;
    }
}
