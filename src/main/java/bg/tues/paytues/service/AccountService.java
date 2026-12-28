package bg.tues.paytues.service;

import bg.tues.paytues.domain.Account;
import bg.tues.paytues.repository.TransactionRepository;

import java.util.List;

/** Справки за сметката на клиент: наличност и история на движенията. */
public class AccountService {

    private final ClientDirectory clients;
    private final TransactionRepository transactions;

    public AccountService(ClientDirectory clients, TransactionRepository transactions) {
        this.clients = clients;
        this.transactions = transactions;
    }

    public Account accountOf(long userId) {
        return clients.accountOf(userId);
    }

    public List<HistoryEntry> history(long userId, HistoryFilter filter) {
        long accountId = clients.accountOf(userId).id();
        return transactions.findByAccountId(accountId).stream()
                .map(transaction -> HistoryEntry.of(transaction, accountId))
                .filter(filter::accepts)
                .toList();
    }
}
