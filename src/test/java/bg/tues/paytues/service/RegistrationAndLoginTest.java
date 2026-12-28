package bg.tues.paytues.service;

import bg.tues.paytues.domain.BusinessRuleException;
import bg.tues.paytues.domain.Money;
import bg.tues.paytues.domain.User;
import bg.tues.paytues.support.TestBank;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistrationAndLoginTest {

    private final TestBank bank = new TestBank();

    @Test
    void newClientGetsAccountWithOwnIban() {
        User client = bank.newClient("Ani");

        assertEquals(Money.parse("100"), bank.balanceOf(client));
        assertTrue(bank.ibanOf(client).belongsToBank("PTUE"));
    }

    @Test
    void passwordIsStoredHashed() {
        assertNotEquals(TestBank.PASSWORD, bank.newClient("Ani").passwordHash());
    }

    @Test
    void emailCanBeUsedOnlyOnce() {
        bank.newClient("Ani");

        assertThrows(BusinessRuleException.class,
                () -> bank.registration.registerClient("Друга Ани", "ANI@example.com", TestBank.PASSWORD));
    }

    @Test
    void shortPasswordIsRejected() {
        assertThrows(BusinessRuleException.class,
                () -> bank.registration.registerClient("Ани", "ani@example.com", "1234567"));
    }

    @Test
    void clientLogsInWithCorrectPassword() {
        User client = bank.newClient("Ani");

        assertEquals(client, bank.authentication.login("Ani@example.com ", TestBank.PASSWORD));
    }

    @Test
    void wrongPasswordAndUnknownEmailGiveTheSameMessage() {
        bank.newClient("Ani");

        String wrongPassword = loginError("ani@example.com", "wrong-password");
        String unknownEmail = loginError("nobody@example.com", TestBank.PASSWORD);

        assertEquals(wrongPassword, unknownEmail);
    }

    private String loginError(String email, String password) {
        return assertThrows(BusinessRuleException.class, () -> bank.authentication.login(email, password))
                .getMessage();
    }
}
