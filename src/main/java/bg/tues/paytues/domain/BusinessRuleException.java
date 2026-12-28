package bg.tues.paytues.domain;

/** Нарушено бизнес правило. Съобщението е предназначено за потребителя. */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
