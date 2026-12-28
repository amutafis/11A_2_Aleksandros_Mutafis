package bg.tues.paytues.web;

import bg.tues.paytues.domain.User;
import bg.tues.paytues.service.AuthenticationService;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.http.staticfiles.Location;
import org.eclipse.jetty.http.HttpCookie;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Настройва уеб сървъра и проверява достъпа до страниците. */
public class WebServer {

    private final AuthenticationService authentication;
    private final List<Controller> controllers;

    public WebServer(AuthenticationService authentication, List<Controller> controllers) {
        this.authentication = authentication;
        this.controllers = List.copyOf(controllers);
    }

    public void start(int port) {
        Javalin.create(this::configure).start(port);
    }

    private void configure(JavalinConfig config) {
        config.showJavalinBanner = false;
        config.staticFiles.add("/public", Location.CLASSPATH);
        config.fileRenderer(new MustacheRenderer());
        config.jetty.modifyServletContextHandler(handler -> {
            handler.getSessionHandler().setHttpOnly(true);
            // Браузърът не изпраща бисквитката при заявки от чужди сайтове (защита от CSRF).
            handler.getSessionHandler().setSameSite(HttpCookie.SameSite.STRICT);
        });
        config.router.mount(routes -> {
            routes.beforeMatched(this::checkAccess);
            routes.get("/", WebServer::redirectToStartPage, Access.PUBLIC);
            controllers.forEach(controller -> controller.registerRoutes(routes));
            routes.error(HttpStatus.NOT_FOUND, ctx -> showError(ctx, "Страницата не е намерена."));
            routes.error(HttpStatus.FORBIDDEN, ctx -> showError(ctx, "Нямате достъп до тази страница."));
            routes.error(HttpStatus.INTERNAL_SERVER_ERROR,
                    ctx -> showError(ctx, "Възникна грешка. Опитайте отново по-късно."));
        });
    }

    private void checkAccess(Context ctx) {
        Optional<User> user = Optional.ofNullable(Session.userId(ctx)).flatMap(authentication::findActiveUser);
        user.ifPresent(found -> Session.setCurrentUser(ctx, found));

        Set<?> allowed = ctx.routeRoles();
        if (allowed.isEmpty() || allowed.contains(Access.PUBLIC)) {
            return;
        }
        if (user.isEmpty()) {
            ctx.redirect("/login");
            ctx.skipRemainingHandlers();
        } else if (!allowed.contains(accessOf(user.get()))) {
            ctx.status(HttpStatus.FORBIDDEN);
            ctx.skipRemainingHandlers();
        }
    }

    private static Access accessOf(User user) {
        return user.isAdmin() ? Access.ADMIN : Access.CLIENT;
    }

    private static void redirectToStartPage(Context ctx) {
        User user = Session.currentUser(ctx);
        if (user == null) {
            ctx.redirect("/login");
        } else {
            ctx.redirect(user.isAdmin() ? "/admin/transfers" : "/dashboard");
        }
    }

    private static void showError(Context ctx, String message) {
        Pages.render(ctx, "error", "Грешка", Map.of("message", message));
    }
}
