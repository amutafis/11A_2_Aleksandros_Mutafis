package bg.tues.paytues.domain;

import java.math.BigDecimal;

/** Неотрицателна сума в евро с точност до цент. */
public record Money(BigDecimal amount) {

    private static final int CENT_DIGITS = 2;
    /** Най-голямата стойност, която се събира в колона NUMERIC(15,2). */
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999999.99");

    // След MAX_AMOUNT: статичните полета се създават по реда, в който са написани.
    public static final Money ZERO = new Money(BigDecimal.ZERO);

    public Money {
        if (amount.signum() < 0) {
            throw new BusinessRuleException("Сумата не може да е отрицателна.");
        }
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw new BusinessRuleException("Сумата е твърде голяма.");
        }
        if (amount.stripTrailingZeros().scale() > CENT_DIGITS) {
            throw new BusinessRuleException("Сумата може да има най-много два знака след запетаята.");
        }
        amount = amount.setScale(CENT_DIGITS);
    }

    /** Приема и точка, и запетая за десетичен знак. */
    public static Money parse(String text) {
        try {
            return new Money(new BigDecimal(text.strip().replace(',', '.')));
        } catch (NumberFormatException e) {
            throw new BusinessRuleException("Невалидна сума.");
        }
    }

    public Money plus(Money other) {
        return new Money(amount.add(other.amount));
    }

    public Money minus(Money other) {
        return new Money(amount.subtract(other.amount));
    }

    public boolean isLessThan(Money other) {
        return amount.compareTo(other.amount) < 0;
    }

    public void requirePositive() {
        if (amount.signum() == 0) {
            throw new BusinessRuleException("Сумата трябва да е по-голяма от нула.");
        }
    }

    @Override
    public String toString() {
        return amount.toPlainString() + " EUR";
    }
}
