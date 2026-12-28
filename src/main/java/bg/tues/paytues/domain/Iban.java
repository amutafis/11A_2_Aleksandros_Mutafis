package bg.tues.paytues.domain;

import java.math.BigInteger;
import java.util.regex.Pattern;

/** Валиден IBAN: проверен формат и контролни цифри (ISO 13616, mod 97). */
public record Iban(String value) {

    private static final Pattern FORMAT = Pattern.compile("[A-Z]{2}\\d{2}[A-Z0-9]{11,30}");
    private static final Pattern BULGARIAN_FORMAT = Pattern.compile("BG\\d{2}[A-Z]{4}\\d{6}[A-Z0-9]{8}");
    private static final String BULGARIA = "BG";
    private static final BigInteger CHECK_MODULUS = BigInteger.valueOf(97);
    private static final int HEADER_LENGTH = 4;
    private static final int BANK_CODE_LENGTH = 4;

    public Iban {
        value = value.replaceAll("\\s", "").toUpperCase();
        if (!hasValidFormat(value) || remainder(value) != 1) {
            throw new BusinessRuleException("Невалиден IBAN.");
        }
    }

    /** Създава български IBAN, като изчислява контролните цифри. */
    public static Iban bulgarian(String bankCode, String branchAndAccount) {
        String accountPart = bankCode + branchAndAccount;
        int checkDigits = CHECK_MODULUS.intValue() + 1 - remainder(BULGARIA + "00" + accountPart);
        return new Iban(BULGARIA + "%02d".formatted(checkDigits) + accountPart);
    }

    public boolean belongsToBank(String bankCode) {
        return value.startsWith(BULGARIA)
                && value.substring(HEADER_LENGTH, HEADER_LENGTH + BANK_CODE_LENGTH).equals(bankCode);
    }

    private static boolean hasValidFormat(String value) {
        Pattern expected = value.startsWith(BULGARIA) ? BULGARIAN_FORMAT : FORMAT;
        return expected.matcher(value).matches();
    }

    /** Първите 4 знака отиват най-отзад, буквите стават числа (A=10 ... Z=35), остатък при деление на 97. */
    private static int remainder(String iban) {
        String rearranged = iban.substring(HEADER_LENGTH) + iban.substring(0, HEADER_LENGTH);
        StringBuilder digits = new StringBuilder();
        for (char symbol : rearranged.toCharArray()) {
            digits.append(Character.getNumericValue(symbol));
        }
        return new BigInteger(digits.toString()).mod(CHECK_MODULUS).intValue();
    }

    @Override
    public String toString() {
        return value;
    }
}
