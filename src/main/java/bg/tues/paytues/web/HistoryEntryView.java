package bg.tues.paytues.web;

import bg.tues.paytues.domain.Transaction;
import bg.tues.paytues.service.Direction;
import bg.tues.paytues.service.HistoryEntry;

import java.util.List;

/** Ред от историята във вида, в който се показва. */
record HistoryEntryView(String date, String counterparty, String description, String amount,
                        boolean incoming, String status, String statusStyle) {

    static List<HistoryEntryView> listOf(List<HistoryEntry> entries) {
        return entries.stream().map(HistoryEntryView::of).toList();
    }

    private static HistoryEntryView of(HistoryEntry entry) {
        Transaction transaction = entry.transaction();
        boolean incoming = entry.direction() == Direction.INCOMING;
        String sign = incoming ? "+" : "−";
        return new HistoryEntryView(
                Labels.of(transaction.createdAt()),
                entry.counterparty().value(),
                transaction.description().text(),
                sign + transaction.amount(),
                incoming,
                Labels.of(transaction.status()),
                transaction.status().name().toLowerCase());
    }
}
