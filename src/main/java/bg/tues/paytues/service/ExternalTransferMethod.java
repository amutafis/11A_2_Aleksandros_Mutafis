package bg.tues.paytues.service;

import bg.tues.paytues.domain.Account;
import bg.tues.paytues.domain.Iban;
import bg.tues.paytues.domain.Transaction;
import bg.tues.paytues.repository.AccountRepository;
import bg.tues.paytues.repository.TransactionRepository;

import java.time.Clock;

/** Превод към друга банка: сумата се удържа веднага, но преводът чака одобрение от администратор. */
public class ExternalTransferMethod implements TransferMethod {

    private final AccountRepository accounts;
    private final TransactionRepository transactions;
    private final Clock clock;
    private final String ownBankCode;

    public ExternalTransferMethod(AccountRepository accounts, TransactionRepository transactions,
                                  Clock clock, String ownBankCode) {
        this.accounts = accounts;
        this.transactions = transactions;
        this.clock = clock;
        this.ownBankCode = ownBankCode;
    }

    @Override
    public boolean supports(Iban recipient) {
        return !recipient.belongsToBank(ownBankCode);
    }

    @Override
    public Transaction execute(TransferOrder order) {
        Account sender = accounts.lockById(order.fromAccountId()).withdraw(order.amount());
        accounts.updateBalance(sender);
        return transactions.add(Transaction.external(
                sender, order.toIban(), order.amount(), order.description(), clock.instant()));
    }
}
