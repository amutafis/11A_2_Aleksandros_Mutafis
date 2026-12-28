package bg.tues.paytues.web;

import io.javalin.router.JavalinDefaultRouting;

/** Група страници, които заедно обслужват една част от приложението. */
public interface Controller {

    void registerRoutes(JavalinDefaultRouting routes);
}
