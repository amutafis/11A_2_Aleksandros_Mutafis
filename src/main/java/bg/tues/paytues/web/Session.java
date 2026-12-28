package bg.tues.paytues.web;

import bg.tues.paytues.domain.User;
import io.javalin.http.Context;

/** Влезлият потребител и еднократните съобщения, пазени в HTTP сесията. */
final class Session {

    private static final String USER_ID = "userId";
    private static final String CURRENT_USER = "currentUser";
    private static final String SUCCESS = "successMessage";
    private static final String ERROR = "errorMessage";

    private Session() {
    }

    static void logIn(Context ctx, User user) {
        ctx.req().getSession();
        // Нов идентификатор на сесията, за да не може да се използва издаден преди входа.
        ctx.req().changeSessionId();
        ctx.sessionAttribute(USER_ID, user.id());
    }

    static void logOut(Context ctx) {
        ctx.req().getSession().invalidate();
    }

    static Long userId(Context ctx) {
        return ctx.sessionAttribute(USER_ID);
    }

    /** Важи само за текущата заявка: потребителят се прочита наново при всяка. */
    static void setCurrentUser(Context ctx, User user) {
        ctx.attribute(CURRENT_USER, user);
    }

    static User currentUser(Context ctx) {
        return ctx.attribute(CURRENT_USER);
    }

    static void showSuccess(Context ctx, String message) {
        ctx.sessionAttribute(SUCCESS, message);
    }

    static void showError(Context ctx, String message) {
        ctx.sessionAttribute(ERROR, message);
    }

    static String takeSuccess(Context ctx) {
        return ctx.consumeSessionAttribute(SUCCESS);
    }

    static String takeError(Context ctx) {
        return ctx.consumeSessionAttribute(ERROR);
    }
}
