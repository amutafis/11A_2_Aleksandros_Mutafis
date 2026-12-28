package bg.tues.paytues.service;

import bg.tues.paytues.domain.Iban;

import java.security.SecureRandom;

/** Генерира IBAN-и на ПейТУЕС: код на банката, клон и вид сметка, случаен номер от 8 цифри. */
public class RandomIbanGenerator implements IbanGenerator {

    private static final String BRANCH_AND_ACCOUNT_TYPE = "000110";
    private static final int ACCOUNT_NUMBER_BOUND = 100_000_000;

    private final SecureRandom random = new SecureRandom();
    private final String bankCode;

    public RandomIbanGenerator(String bankCode) {
        this.bankCode = bankCode;
    }

    @Override
    public Iban next() {
        String accountNumber = "%08d".formatted(random.nextInt(ACCOUNT_NUMBER_BOUND));
        return Iban.bulgarian(bankCode, BRANCH_AND_ACCOUNT_TYPE + accountNumber);
    }
}
