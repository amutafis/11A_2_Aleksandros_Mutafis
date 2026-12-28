package bg.tues.paytues.web;

import bg.tues.paytues.domain.BusinessRuleException;
import bg.tues.paytues.domain.Description;
import bg.tues.paytues.domain.Iban;
import bg.tues.paytues.domain.Money;
import bg.tues.paytues.domain.Transaction;
import bg.tues.paytues.service.TransferService;
import io.javalin.http.Context;
import io.javalin.router.JavalinDefaultRouting;

/** Нареждане на преводи. */
public class TransferController implements Controller {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @Override
    public void registerRoutes(JavalinDefaultRouting routes) {
        routes.get("/transfers", ctx -> Pages.render(ctx, "transfer", "Нов превод"), Access.CLIENT);
        routes.post("/transfers", this::transfer, Access.CLIENT);
    }

    private void transfer(Context ctx) {
        try {
            Transaction transaction = transferService.transfer(
                    Session.currentUser(ctx).id(),
                    new Iban(Forms.field(ctx, "iban")),
                    Money.parse(Forms.field(ctx, "amount")),
                    new Description(Forms.field(ctx, "description")));
            Session.showSuccess(ctx, transaction.isExternal()
                    ? "Преводът е приет и чака одобрение."
                    : "Преводът е изпълнен.");
            ctx.redirect("/dashboard");
        } catch (BusinessRuleException e) {
            Session.showError(ctx, e.getMessage());
            ctx.redirect("/transfers");
        }
    }
}
