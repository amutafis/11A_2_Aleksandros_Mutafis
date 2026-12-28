package bg.tues.paytues.web;

import bg.tues.paytues.domain.TransactionStatus;
import bg.tues.paytues.service.AccountService;
import bg.tues.paytues.service.Direction;
import bg.tues.paytues.service.HistoryEntry;
import bg.tues.paytues.service.HistoryFilter;
import bg.tues.paytues.service.PaymentRequestService;
import io.javalin.http.BadRequestResponse;
import io.javalin.http.Context;
import io.javalin.router.JavalinDefaultRouting;

import java.util.List;
import java.util.Map;

/** Начална страница на клиента и история на движенията. */
public class AccountController implements Controller {

    private static final int RECENT_ENTRIES = 5;

    private final AccountService accountService;
    private final PaymentRequestService paymentRequests;

    public AccountController(AccountService accountService, PaymentRequestService paymentRequests) {
        this.accountService = accountService;
        this.paymentRequests = paymentRequests;
    }

    @Override
    public void registerRoutes(JavalinDefaultRouting routes) {
        routes.get("/dashboard", this::showDashboard, Access.CLIENT);
        routes.get("/history", this::showHistory, Access.CLIENT);
    }

    private void showDashboard(Context ctx) {
        long userId = Session.currentUser(ctx).id();
        List<HistoryEntry> recent = accountService.history(userId, HistoryFilter.NONE).stream()
                .limit(RECENT_ENTRIES)
                .toList();
        long waitingRequests = paymentRequests.receivedBy(userId).stream()
                .map(PaymentRequestView::of)
                .filter(PaymentRequestView::pending)
                .count();
        Pages.render(ctx, "dashboard", "Моята сметка", Map.of(
                "account", accountService.accountOf(userId),
                "entries", HistoryEntryView.listOf(recent),
                "hasWaitingRequests", waitingRequests > 0,
                "waitingRequests", waitingRequests));
    }

    private void showHistory(Context ctx) {
        Direction direction = optionalParam(ctx, "direction", Direction.class);
        TransactionStatus status = optionalParam(ctx, "status", TransactionStatus.class);
        List<HistoryEntry> entries = accountService.history(
                Session.currentUser(ctx).id(), new HistoryFilter(direction, status));
        Pages.render(ctx, "history", "История", Map.of(
                "directions", SelectOption.listOf(Direction.values(), direction, Labels::of),
                "statuses", SelectOption.listOf(TransactionStatus.values(), status, Labels::of),
                "entries", HistoryEntryView.listOf(entries)));
    }

    /** Празна стойност от формуляра означава, че няма филтър. */
    private static <E extends Enum<E>> E optionalParam(Context ctx, String name, Class<E> type) {
        String value = ctx.queryParam(name);
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException e) {
            throw new BadRequestResponse("Невалидна стойност за " + name);
        }
    }
}
