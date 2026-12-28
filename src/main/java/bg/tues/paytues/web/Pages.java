package bg.tues.paytues.web;

import bg.tues.paytues.domain.User;
import io.javalin.http.Context;

import java.util.HashMap;
import java.util.Map;

/** Показва шаблон заедно с общите за всички страници данни (меню и съобщения). */
final class Pages {

    private Pages() {
    }

    static void render(Context ctx, String template, String title, Map<String, ?> content) {
        User user = Session.currentUser(ctx);
        Map<String, Object> model = new HashMap<>(content);
        model.put("title", title);
        model.put("user", user);
        model.put("isClient", user != null && !user.isAdmin());
        model.put("isAdmin", user != null && user.isAdmin());
        model.put("success", Session.takeSuccess(ctx));
        model.put("error", Session.takeError(ctx));
        ctx.render(template, model);
    }

    static void render(Context ctx, String template, String title) {
        render(ctx, template, title, Map.of());
    }
}
