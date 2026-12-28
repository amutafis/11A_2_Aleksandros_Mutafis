package bg.tues.paytues.domain;

import java.time.Instant;

/** Превод. {@code toAccountId} е null, когато получателят е в друга банка. */
public record Transaction(
        Long id,
        long fromAccountId,
        Iban fromIban,
        Long toAccountId,
        Iban toIban,
        Money amount,
        Description description,
        TransactionStatus status,
        Instant createdAt,
        Long approvedBy,
        Instant decidedAt) {

    /** Вътрешният превод е завършен още при създаването си. */
    public static Transaction internal(Account from, Account to, Money amount, Description description, Instant now) {
        return new Transaction(null, from.id(), from.iban(), to.id(), to.iban(), amount, description,
                TransactionStatus.COMPLETED, now, null, null);
    }

    /** Външният превод чака решение на администратор. */
    public static Transaction external(Account from, Iban to, Money amount, Description description, Instant now) {
        return new Transaction(null, from.id(), from.iban(), null, to, amount, description,
                TransactionStatus.PENDING, now, null, null);
    }

    public Transaction approve(long adminId, Instant now) {
        return decide(TransactionStatus.COMPLETED, adminId, now);
    }

    public Transaction reject(long adminId, Instant now) {
        return decide(TransactionStatus.REJECTED, adminId, now);
    }

    public boolean isExternal() {
        return toAccountId == null;
    }

    public Transaction withId(long newId) {
        return new Transaction(newId, fromAccountId, fromIban, toAccountId, toIban, amount, description,
                status, createdAt, approvedBy, decidedAt);
    }

    private Transaction decide(TransactionStatus decision, long adminId, Instant now) {
        if (status != TransactionStatus.PENDING) {
            throw new BusinessRuleException("Преводът вече е обработен.");
        }
        return new Transaction(id, fromAccountId, fromIban, toAccountId, toIban, amount, description,
                decision, createdAt, adminId, now);
    }
}
