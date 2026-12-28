package bg.tues.paytues.web;

import bg.tues.paytues.domain.BusinessRuleException;
import bg.tues.paytues.service.AuthenticationService;
import bg.tues.paytues.service.RegistrationService;
import io.javalin.http.Context;
import io.javalin.router.JavalinDefaultRouting;

/** Регистрация, вход и изход. */
public class AuthController implements Controller {

    private final RegistrationService registration;
    private final AuthenticationService authentication;

    public AuthController(RegistrationService registration, AuthenticationService authentication) {
        this.registration = registration;
        this.authentication = authentication;
    }

    @Override
    public void registerRoutes(JavalinDefaultRouting routes) {
        routes.get("/login", ctx -> Pages.render(ctx, "login", "Вход"), Access.PUBLIC);
        routes.post("/login", this::logIn, Access.PUBLIC);
        routes.get("/register", ctx -> Pages.render(ctx, "register", "Регистрация"), Access.PUBLIC);
        routes.post("/register", this::register, Access.PUBLIC);
        routes.post("/logout", AuthController::logOut, Access.PUBLIC);
    }

    private void logIn(Context ctx) {
        try {
            Session.logIn(ctx, authentication.login(Forms.field(ctx, "email"), Forms.field(ctx, "password")));
            ctx.redirect("/");
        } catch (BusinessRuleException e) {
            Session.showError(ctx, e.getMessage());
            ctx.redirect("/login");
        }
    }

    private void register(Context ctx) {
        try {
            Session.logIn(ctx, registration.registerClient(
                    Forms.field(ctx, "fullName"), Forms.field(ctx, "email"), Forms.field(ctx, "password")));
            Session.showSuccess(ctx, "Добре дошли! Сметката ви е открита.");
            ctx.redirect("/dashboard");
        } catch (BusinessRuleException e) {
            Session.showError(ctx, e.getMessage());
            ctx.redirect("/register");
        }
    }

    private static void logOut(Context ctx) {
        Session.logOut(ctx);
        ctx.redirect("/login");
    }
}
