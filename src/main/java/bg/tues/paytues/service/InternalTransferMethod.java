package bg.tues.paytues.service;

import bg.tues.paytues.domain.Account;
import bg.tues.paytues.domain.BusinessRuleException;
import bg.tues.paytues.domain.Iban;
import bg.tues.paytues.domain.Transaction;
import bg.tues.paytues.repository.AccountRepository;
import bg.tues.paytues.repository.TransactionRepository;

import java.time.Clock;

/** Превод към друг клиент на ПейТУЕС: парите пристигат веднага. */
public class InternalTransferMethod implements TransferMethod {

    private final AccountRepository accounts;
    private final TransactionRepository transactions;
    private final Clock clock;
    private final String ownBankCode;

    public InternalTransferMethod(AccountRepository accounts, TransactionRepository transactions,
                                  Clock clock, String ownBankCode) {
        this.accounts = accounts;
        this.transactions = transactions;
        this.clock = clock;
        this.ownBankCode = ownBankCode;
    }

    @Override
    public boolean supports(Iban recipient) {
        return recipient.belongsToBank(ownBankCode);
    }

    @Override
    public Transaction execute(TransferOrder order) {
        long recipientId = accounts.findByIban(order.toIban())
                .orElseThrow(() -> new BusinessRuleException("Няма сметка с този IBAN в ПейТУЕС."))
                .id();
        if (recipientId == order.fromAccountId()) {
            throw new BusinessRuleException("Не можете да превеждате към собствената си сметка.");
        }

        lockInFixedOrder(order.fromAccountId(), recipientId);
        Account sender = accounts.lockById(order.fromAccountId()).withdraw(order.amount());
        Account recipient = accounts.lockById(recipientId).deposit(order.amount());
        accounts.updateBalance(sender);
        accounts.updateBalance(recipient);
        return transactions.add(Transaction.internal(
                sender, recipient, order.amount(), order.description(), clock.instant()));
    }

    /** Еднаквият ред пази от deadlock, когато двама клиенти си превеждат един на друг едновременно. */
    private void lockInFixedOrder(long firstId, long secondId) {
        accounts.lockById(Math.min(firstId, secondId));
        accounts.lockById(Math.max(firstId, secondId));
    }
}
