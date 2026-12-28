package bg.tues.paytues.service;

import bg.tues.paytues.domain.Iban;
import bg.tues.paytues.domain.Transaction;

/** Начин за изпълнение на превод (Strategy). Изборът зависи от банката на получателя. */
public interface TransferMethod {

    boolean supports(Iban recipient);

    /** Извиква се в рамките на вече започната UnitOfWork. */
    Transaction execute(TransferOrder order);
}
