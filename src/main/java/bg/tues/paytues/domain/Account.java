package bg.tues.paytues.domain;

/** Сметка на клиент. Обектът е неизменяем: всяка операция връща нова сметка. */
public record Account(Long id, long userId, Iban iban, Money balance) {

    public Account withId(long newId) {
        return new Account(newId, userId, iban, balance);
    }

    public Account withdraw(Money amount) {
        if (balance.isLessThan(amount)) {
            throw new InsufficientFundsException();
        }
        return new Account(id, userId, iban, balance.minus(amount));
    }

    public Account deposit(Money amount) {
        return new Account(id, userId, iban, balance.plus(amount));
    }
}
