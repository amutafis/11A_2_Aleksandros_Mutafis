package bg.tues.paytues.domain;

public class ClientBlockedException extends BusinessRuleException {

    public ClientBlockedException() {
        super("Профилът е блокиран. Свържете се с администратор.");
    }
}
