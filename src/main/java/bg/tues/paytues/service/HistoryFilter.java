package bg.tues.paytues.service;

import bg.tues.paytues.domain.TransactionStatus;

/** Филтър за историята. Стойност null означава „без ограничение“. */
public record HistoryFilter(Direction direction, TransactionStatus status) {

    public static final HistoryFilter NONE = new HistoryFilter(null, null);

    boolean accepts(HistoryEntry entry) {
        return (direction == null || direction == entry.direction())
                && (status == null || status == entry.transaction().status());
    }
}
