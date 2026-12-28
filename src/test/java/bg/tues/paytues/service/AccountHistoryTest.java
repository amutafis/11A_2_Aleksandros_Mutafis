package bg.tues.paytues.service;

import bg.tues.paytues.domain.Transaction;
import bg.tues.paytues.domain.TransactionStatus;
import bg.tues.paytues.domain.User;
import bg.tues.paytues.support.TestBank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountHistoryTest {

    private final TestBank bank = new TestBank();
    private User ani;
    private User boris;
    private Transaction sent;
    private Transaction received;
    private Transaction pending;

    @BeforeEach
    void createHistory() {
        ani = bank.newClient("Ani");
        boris = bank.newClient("Boris");
        sent = bank.transfer(ani, boris, "10");
        received = bank.transfer(boris, ani, "5");
        pending = bank.transfer(ani, TestBank.EXTERNAL_IBAN, "20");
    }

    @Test
    void showsAllMovementsNewestFirst() {
        assertEquals(List.of(pending, received, sent), history(HistoryFilter.NONE));
    }

    @Test
    void filtersByDirection() {
        assertEquals(List.of(received), history(new HistoryFilter(Direction.INCOMING, null)));
    }

    @Test
    void filtersByDirectionAndStatusTogether() {
        assertEquals(List.of(sent),
                history(new HistoryFilter(Direction.OUTGOING, TransactionStatus.COMPLETED)));
    }

    @Test
    void counterpartyIsTheOtherSide() {
        HistoryEntry incoming = bank.accountService
                .history(ani.id(), new HistoryFilter(Direction.INCOMING, null)).getFirst();

        assertEquals(bank.ibanOf(boris), incoming.counterparty());
    }

    private List<Transaction> history(HistoryFilter filter) {
        return bank.accountService.history(ani.id(), filter).stream().map(HistoryEntry::transaction).toList();
    }
}
