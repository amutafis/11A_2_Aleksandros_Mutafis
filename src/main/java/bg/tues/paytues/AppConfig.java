package bg.tues.paytues;

import bg.tues.paytues.domain.Money;

import java.util.Map;

/** Настройките на приложението, прочетени от променливите на средата. */
record AppConfig(int port, String databaseUrl, String databaseUser, String databasePassword,
                 String adminEmail, String adminPassword, Money startingBalance) {

    static AppConfig from(Map<String, String> environment) {
        return new AppConfig(
                Integer.parseInt(environment.getOrDefault("PORT", "8080")),
                required(environment, "DB_URL"),
                required(environment, "DB_USER"),
                required(environment, "DB_PASSWORD"),
                required(environment, "ADMIN_EMAIL"),
                required(environment, "ADMIN_PASSWORD"),
                Money.parse(environment.getOrDefault("STARTING_BALANCE", "0")));
    }

    private static String required(Map<String, String> environment, String name) {
        String value = environment.get(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Липсва променлива на средата: " + name);
        }
        return value;
    }
}
