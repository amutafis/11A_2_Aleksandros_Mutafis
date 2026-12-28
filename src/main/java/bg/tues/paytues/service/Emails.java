package bg.tues.paytues.service;

/** Имейлите се пазят и търсят в един и същ вид, независимо как ги е въвел потребителят. */
final class Emails {

    private Emails() {
    }

    static String normalize(String email) {
        return email.strip().toLowerCase();
    }
}
