package bg.tues.paytues.domain;

public class InsufficientFundsException extends BusinessRuleException {

    public InsufficientFundsException() {
        super("Недостатъчна наличност по сметката.");
    }
}
