package bg.tues.paytues.service;

import bg.tues.paytues.domain.Iban;
import bg.tues.paytues.domain.Transaction;

/** Превод, видян от страната на конкретна сметка: входящ или изходящ. */
public record HistoryEntry(Transaction transaction, Direction direction) {

    static HistoryEntry of(Transaction transaction, long accountId) {
        Direction direction = transaction.fromAccountId() == accountId ? Direction.OUTGOING : Direction.INCOMING;
        return new HistoryEntry(transaction, direction);
    }

    /** IBAN на другата страна по превода. */
    public Iban counterparty() {
        return direction == Direction.OUTGOING ? transaction.toIban() : transaction.fromIban();
    }
}
