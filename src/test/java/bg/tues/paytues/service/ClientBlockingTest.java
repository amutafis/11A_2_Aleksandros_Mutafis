package bg.tues.paytues.service;

import bg.tues.paytues.domain.BusinessRuleException;
import bg.tues.paytues.domain.ClientBlockedException;
import bg.tues.paytues.domain.Description;
import bg.tues.paytues.domain.Money;
import bg.tues.paytues.domain.User;
import bg.tues.paytues.support.TestBank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientBlockingTest {

    private final TestBank bank = new TestBank();
    private User ani;
    private User boris;
    private User admin;

    @BeforeEach
    void blockAni() {
        ani = bank.newClient("Ani");
        boris = bank.newClient("Boris");
        admin = bank.newAdmin();
        bank.administration.block(admin.id(), ani.id());
    }

    @Test
    void blockedClientCannotLogIn() {
        assertThrows(ClientBlockedException.class,
                () -> bank.authentication.login(ani.email(), TestBank.PASSWORD));
    }

    @Test
    void alreadyLoggedInClientLosesAccess() {
        assertTrue(bank.authentication.findActiveUser(ani.id()).isEmpty());
    }

    @Test
    void blockedClientCannotMoveOrRequestMoney() {
        assertThrows(ClientBlockedException.class, () -> bank.transfer(ani, boris, "10"));
        assertThrows(ClientBlockedException.class, () -> bank.paymentRequests.request(
                ani.id(), boris.email(), Money.parse("10"), new Description("")));
    }

    @Test
    void blockedClientStillReceivesMoney() {
        bank.transfer(boris, ani, "10");

        assertEquals(Money.parse("110"), bank.balanceOf(ani));
    }

    @Test
    void unblockingRestoresAccess() {
        bank.administration.unblock(admin.id(), ani.id());

        assertEquals(ani, bank.authentication.login(ani.email(), TestBank.PASSWORD));
    }

    @Test
    void onlyAdminCanBlock() {
        assertThrows(BusinessRuleException.class, () -> bank.administration.block(ani.id(), boris.id()));
    }

    @Test
    void adminCannotBeBlocked() {
        assertThrows(BusinessRuleException.class, () -> bank.administration.block(admin.id(), admin.id()));
    }
}
