package bg.tues.paytues.service;

import bg.tues.paytues.domain.BusinessRuleException;
import bg.tues.paytues.domain.Money;
import bg.tues.paytues.domain.Transaction;
import bg.tues.paytues.domain.TransactionStatus;
import bg.tues.paytues.domain.User;
import bg.tues.paytues.support.TestBank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransferApprovalServiceTest {

    private final TestBank bank = new TestBank();
    private User ani;
    private User admin;
    private Transaction pending;

    @BeforeEach
    void createPendingTransfer() {
        ani = bank.newClient("Ani");
        admin = bank.newAdmin();
        pending = bank.transfer(ani, TestBank.EXTERNAL_IBAN, "40");
    }

    @Test
    void approvalCompletesTheTransferAndRecordsWhoDecided() {
        bank.approvals.approve(admin.id(), pending.id());

        Transaction decided = onlyTransactionOf(ani);
        assertEquals(TransactionStatus.COMPLETED, decided.status());
        assertEquals(admin.id(), decided.approvedBy());
        assertEquals(TestBank.NOW, decided.decidedAt());
        assertEquals(Money.parse("60"), bank.balanceOf(ani));
        assertTrue(bank.approvals.pendingTransfers(admin.id()).isEmpty());
    }

    @Test
    void rejectionReturnsTheMoney() {
        bank.approvals.reject(admin.id(), pending.id());

        assertEquals(TransactionStatus.REJECTED, onlyTransactionOf(ani).status());
        assertEquals(Money.parse("100"), bank.balanceOf(ani));
    }

    @Test
    void moneyCannotBeReturnedTwice() {
        bank.approvals.reject(admin.id(), pending.id());

        assertThrows(BusinessRuleException.class, () -> bank.approvals.reject(admin.id(), pending.id()));
        assertEquals(Money.parse("100"), bank.balanceOf(ani));
    }

    @Test
    void clientCannotApproveTransfers() {
        assertThrows(BusinessRuleException.class, () -> bank.approvals.approve(ani.id(), pending.id()));

        assertEquals(List.of(pending), bank.approvals.pendingTransfers(admin.id()));
    }

    private Transaction onlyTransactionOf(User client) {
        List<HistoryEntry> history = bank.accountService.history(client.id(), HistoryFilter.NONE);
        assertEquals(1, history.size());
        return history.getFirst().transaction();
    }
}
