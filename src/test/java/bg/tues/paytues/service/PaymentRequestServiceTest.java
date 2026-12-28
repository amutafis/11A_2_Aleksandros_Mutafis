package bg.tues.paytues.service;

import bg.tues.paytues.domain.BusinessRuleException;
import bg.tues.paytues.domain.Description;
import bg.tues.paytues.domain.InsufficientFundsException;
import bg.tues.paytues.domain.Money;
import bg.tues.paytues.domain.PaymentRequest;
import bg.tues.paytues.domain.PaymentRequestStatus;
import bg.tues.paytues.domain.User;
import bg.tues.paytues.support.TestBank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentRequestServiceTest {

    private final TestBank bank = new TestBank();
    private User ani;
    private User boris;

    @BeforeEach
    void createClients() {
        ani = bank.newClient("Ani");
        boris = bank.newClient("Boris");
    }

    @Test
    void payingMovesMoneyAndLinksTheTransaction() {
        PaymentRequest request = aniRequestsFromBoris("25");

        bank.paymentRequests.pay(boris.id(), request.id());

        PaymentRequest paid = bank.paymentRequests.sentBy(ani.id()).getFirst();
        assertEquals(PaymentRequestStatus.PAID, paid.status());
        assertNotNull(paid.transactionId());
        assertEquals(Money.parse("125"), bank.balanceOf(ani));
        assertEquals(Money.parse("75"), bank.balanceOf(boris));
    }

    @Test
    void requestCannotBePaidTwice() {
        PaymentRequest request = aniRequestsFromBoris("25");
        bank.paymentRequests.pay(boris.id(), request.id());

        assertThrows(BusinessRuleException.class, () -> bank.paymentRequests.pay(boris.id(), request.id()));
        assertEquals(Money.parse("75"), bank.balanceOf(boris));
    }

    @Test
    void requestStaysPendingWhenPayerHasNotEnoughMoney() {
        PaymentRequest request = aniRequestsFromBoris("500");

        assertThrows(InsufficientFundsException.class,
                () -> bank.paymentRequests.pay(boris.id(), request.id()));
        assertEquals(PaymentRequestStatus.PENDING, statusOfOnlyRequest());
    }

    @Test
    void payerCanDecline() {
        bank.paymentRequests.decline(boris.id(), aniRequestsFromBoris("25").id());

        assertEquals(PaymentRequestStatus.DECLINED, statusOfOnlyRequest());
        assertEquals(Money.parse("100"), bank.balanceOf(boris));
    }

    @Test
    void requesterCanCancel() {
        bank.paymentRequests.cancel(ani.id(), aniRequestsFromBoris("25").id());

        assertEquals(PaymentRequestStatus.CANCELLED, statusOfOnlyRequest());
    }

    @Test
    void strangerCannotTouchTheRequest() {
        long requestId = aniRequestsFromBoris("25").id();
        User stranger = bank.newClient("Viktor");

        assertThrows(BusinessRuleException.class, () -> bank.paymentRequests.pay(stranger.id(), requestId));
        assertThrows(BusinessRuleException.class, () -> bank.paymentRequests.decline(stranger.id(), requestId));
        assertThrows(BusinessRuleException.class, () -> bank.paymentRequests.cancel(stranger.id(), requestId));
    }

    @Test
    void clientCannotRequestFromThemselves() {
        assertThrows(BusinessRuleException.class, () -> bank.paymentRequests.request(
                ani.id(), ani.email(), Money.parse("5"), new Description("")));
    }

    private PaymentRequest aniRequestsFromBoris(String amount) {
        return bank.paymentRequests.request(ani.id(), boris.email(), Money.parse(amount), new Description("обяд"));
    }

    private PaymentRequestStatus statusOfOnlyRequest() {
        return bank.paymentRequests.sentBy(ani.id()).getFirst().status();
    }
}
