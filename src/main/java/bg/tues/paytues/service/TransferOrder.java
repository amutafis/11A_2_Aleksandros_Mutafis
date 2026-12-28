package bg.tues.paytues.service;

import bg.tues.paytues.domain.Description;
import bg.tues.paytues.domain.Iban;
import bg.tues.paytues.domain.Money;

/** Нареждане за превод: от коя сметка, към кой IBAN, колко и защо. */
public record TransferOrder(long fromAccountId, Iban toIban, Money amount, Description description) {
}
