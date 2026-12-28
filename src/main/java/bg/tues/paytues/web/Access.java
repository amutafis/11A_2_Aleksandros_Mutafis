package bg.tues.paytues.web;

import io.javalin.security.RouteRole;

/** Кой може да отваря дадена страница. */
enum Access implements RouteRole {
    PUBLIC,
    CLIENT,
    ADMIN
}
