package bg.tues.paytues.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IbanTest {

    @Test
    void ignoresSpacesAndLetterCase() {
        assertEquals("BG80BNBG96611020345678", new Iban("bg80 bnbg 9661 1020 3456 78").value());
    }

    @Test
    void acceptsForeignIban() {
        assertEquals("DE89370400440532013000", new Iban("DE89370400440532013000").value());
    }

    @Test
    void calculatesCheckDigits() {
        assertEquals("BG80BNBG96611020345678", Iban.bulgarian("BNBG", "96611020345678").value());
    }

    @Test
    void recognizesTheBank() {
        Iban iban = new Iban("BG80BNBG96611020345678");

        assertTrue(iban.belongsToBank("BNBG"));
        assertFalse(iban.belongsToBank("PTUE"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "BG81BNBG96611020345678", "BG80BNBG9661102034567", "не е iban"})
    void rejectsInvalidIban(String text) {
        assertThrows(BusinessRuleException.class, () -> new Iban(text));
    }
}
