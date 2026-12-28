package bg.tues.paytues.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyTest {

    @Test
    void addsWithoutRoundingErrors() {
        assertEquals(Money.parse("0.30"), Money.parse("0.10").plus(Money.parse("0.20")));
    }

    @Test
    void acceptsCommaAndIgnoresTrailingZeros() {
        assertEquals(Money.parse("12.50"), Money.parse(" 12,5 "));
        assertEquals("12.50 EUR", Money.parse("12.5").toString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "0.001", "abc", "", "10000000000000"})
    void rejectsInvalidAmounts(String text) {
        assertThrows(BusinessRuleException.class, () -> Money.parse(text));
    }
}
