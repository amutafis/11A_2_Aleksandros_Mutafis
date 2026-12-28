package bg.tues.paytues.web;

import bg.tues.paytues.domain.Transaction;

import java.util.List;

/** Чакащ външен превод във вида, в който го вижда администраторът. */
record PendingTransferView(long id, String date, String from, String to, String description, String amount) {

    static List<PendingTransferView> listOf(List<Transaction> transactions) {
        return transactions.stream().map(PendingTransferView::of).toList();
    }

    private static PendingTransferView of(Transaction transaction) {
        return new PendingTransferView(
                transaction.id(),
                Labels.of(transaction.createdAt()),
                transaction.fromIban().value(),
                transaction.toIban().value(),
                transaction.description().text(),
                transaction.amount().toString());
    }
}
