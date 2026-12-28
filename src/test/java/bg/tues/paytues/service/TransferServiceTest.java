package bg.tues.paytues.service;

import bg.tues.paytues.domain.BusinessRuleException;
import bg.tues.paytues.domain.Iban;
import bg.tues.paytues.domain.InsufficientFundsException;
import bg.tues.paytues.domain.Money;
import bg.tues.paytues.domain.Transaction;
import bg.tues.paytues.domain.TransactionStatus;
import bg.tues.paytues.domain.User;
import bg.tues.paytues.support.TestBank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferServiceTest {

    private final TestBank bank = new TestBank();
    private User ani;
    private User boris;

    @BeforeEach
    void createClients() {
        ani = bank.newClient("Ani");
        boris = bank.newClient("Boris");
    }

    @Test
    void internalTransferMovesMoneyImmediately() {
        Transaction transaction = bank.transfer(ani, boris, "30.50");

        assertEquals(TransactionStatus.COMPLETED, transaction.status());
        assertEquals(Money.parse("69.50"), bank.balanceOf(ani));
        assertEquals(Money.parse("130.50"), bank.balanceOf(boris));
    }

    @Test
    void wholeBalanceCanBeSent() {
        bank.transfer(ani, boris, "100");

        assertEquals(Money.ZERO, bank.balanceOf(ani));
    }

    @Test
    void transferAboveBalanceIsRejectedAndChangesNothing() {
        assertThrows(InsufficientFundsException.class, () -> bank.transfer(ani, boris, "100.01"));

        assertEquals(Money.parse("100"), bank.balanceOf(ani));
        assertEquals(Money.parse("100"), bank.balanceOf(boris));
    }

    @Test
    void zeroAmountIsRejected() {
        assertThrows(BusinessRuleException.class, () -> bank.transfer(ani, boris, "0"));
    }

    @Test
    void transferToOwnAccountIsRejected() {
        assertThrows(BusinessRuleException.class, () -> bank.transfer(ani, ani, "10"));
    }

    @Test
    void unknownPayTuesIbanIsRejectedInsteadOfTreatedAsExternal() {
        Iban unknown = Iban.bulgarian("PTUE", "99999999999999");

        assertThrows(BusinessRuleException.class, () -> bank.transfer(ani, unknown, "10"));
        assertEquals(Money.parse("100"), bank.balanceOf(ani));
    }

    @Test
    void externalTransferHoldsMoneyAndWaitsForApproval() {
        Transaction transaction = bank.transfer(ani, TestBank.EXTERNAL_IBAN, "40");

        assertEquals(TransactionStatus.PENDING, transaction.status());
        assertEquals(Money.parse("60"), bank.balanceOf(ani));
    }
}
