package bg.tues.paytues.web;

import bg.tues.paytues.domain.BusinessRuleException;
import io.javalin.http.BadRequestResponse;
import io.javalin.http.Context;

/** Общото поведение на всички формуляри. */
final class Forms {

    private Forms() {
    }

    /** Изпълнява действието, пренасочва към страницата и там показва успеха или нарушеното правило. */
    static void submit(Context ctx, String nextPage, String successMessage, Runnable action) {
        try {
            action.run();
            Session.showSuccess(ctx, successMessage);
        } catch (BusinessRuleException e) {
            Session.showError(ctx, e.getMessage());
        }
        ctx.redirect(nextPage);
    }

    static String field(Context ctx, String name) {
        String value = ctx.formParam(name);
        if (value == null) {
            throw new BadRequestResponse("Липсва поле: " + name);
        }
        return value;
    }

    static long idFromPath(Context ctx) {
        return ctx.pathParamAsClass("id", Long.class).get();
    }
}
