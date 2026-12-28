package bg.tues.paytues.domain;

/** Основание за плащане. Може да е празно, но не и по-дълго от позволеното. */
public record Description(String text) {

    private static final int MAX_LENGTH = 140;

    public Description {
        text = text == null ? "" : text.strip();
        if (text.length() > MAX_LENGTH) {
            throw new BusinessRuleException("Основанието може да е най-много " + MAX_LENGTH + " знака.");
        }
    }

    @Override
    public String toString() {
        return text;
    }
}
