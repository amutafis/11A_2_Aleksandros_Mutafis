package bg.tues.paytues.web;

import bg.tues.paytues.domain.Description;
import bg.tues.paytues.domain.Money;
import bg.tues.paytues.service.PaymentRequestService;
import io.javalin.http.Context;
import io.javalin.router.JavalinDefaultRouting;

import java.util.Map;

/** Изпращане, плащане, отказване и оттегляне на заявки за плащане. */
public class PaymentRequestController implements Controller {

    private static final String PAGE = "/requests";

    private final PaymentRequestService paymentRequests;

    public PaymentRequestController(PaymentRequestService paymentRequests) {
        this.paymentRequests = paymentRequests;
    }

    @Override
    public void registerRoutes(JavalinDefaultRouting routes) {
        routes.get(PAGE, this::showRequests, Access.CLIENT);
        routes.post(PAGE, this::send, Access.CLIENT);
        routes.post(PAGE + "/{id}/pay", this::pay, Access.CLIENT);
        routes.post(PAGE + "/{id}/decline", this::decline, Access.CLIENT);
        routes.post(PAGE + "/{id}/cancel", this::cancel, Access.CLIENT);
    }

    private void showRequests(Context ctx) {
        long userId = Session.currentUser(ctx).id();
        Pages.render(ctx, "requests", "Заявки за плащане", Map.of(
                "received", PaymentRequestView.listOf(paymentRequests.receivedBy(userId)),
                "sent", PaymentRequestView.listOf(paymentRequests.sentBy(userId))));
    }

    private void send(Context ctx) {
        Forms.submit(ctx, PAGE, "Заявката е изпратена.", () -> paymentRequests.request(
                Session.currentUser(ctx).id(),
                Forms.field(ctx, "email"),
                Money.parse(Forms.field(ctx, "amount")),
                new Description(Forms.field(ctx, "description"))));
    }

    private void pay(Context ctx) {
        Forms.submit(ctx, PAGE, "Заявката е платена.",
                () -> paymentRequests.pay(Session.currentUser(ctx).id(), Forms.idFromPath(ctx)));
    }

    private void decline(Context ctx) {
        Forms.submit(ctx, PAGE, "Заявката е отказана.",
                () -> paymentRequests.decline(Session.currentUser(ctx).id(), Forms.idFromPath(ctx)));
    }

    private void cancel(Context ctx) {
        Forms.submit(ctx, PAGE, "Заявката е оттеглена.",
                () -> paymentRequests.cancel(Session.currentUser(ctx).id(), Forms.idFromPath(ctx)));
    }
}
