package bg.tues.paytues.domain;

import java.time.Instant;

/** Заявка за плащане: {@code requester} иска пари от {@code payer}. */
public record PaymentRequest(
        Long id,
        long requesterId,
        String requesterName,
        long payerId,
        String payerName,
        Money amount,
        Description description,
        PaymentRequestStatus status,
        Instant createdAt,
        Long transactionId) {

    public static PaymentRequest create(User requester, User payer, Money amount, Description description, Instant now) {
        if (requester.id().equals(payer.id())) {
            throw new BusinessRuleException("Не можете да поискате плащане от себе си.");
        }
        amount.requirePositive();
        return new PaymentRequest(null, requester.id(), requester.fullName(), payer.id(), payer.fullName(),
                amount, description, PaymentRequestStatus.PENDING, now, null);
    }

    public PaymentRequest payWith(long paymentTransactionId) {
        return close(PaymentRequestStatus.PAID, paymentTransactionId);
    }

    public PaymentRequest decline() {
        return close(PaymentRequestStatus.DECLINED, null);
    }

    public PaymentRequest cancel() {
        return close(PaymentRequestStatus.CANCELLED, null);
    }

    public PaymentRequest withId(long newId) {
        return new PaymentRequest(newId, requesterId, requesterName, payerId, payerName, amount, description,
                status, createdAt, transactionId);
    }

    public void requirePending() {
        if (status != PaymentRequestStatus.PENDING) {
            throw new BusinessRuleException("Заявката вече е приключена.");
        }
    }

    private PaymentRequest close(PaymentRequestStatus newStatus, Long paymentTransactionId) {
        requirePending();
        return new PaymentRequest(id, requesterId, requesterName, payerId, payerName, amount, description,
                newStatus, createdAt, paymentTransactionId);
    }
}
