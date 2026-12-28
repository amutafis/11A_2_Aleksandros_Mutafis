package bg.tues.paytues.service;

import bg.tues.paytues.domain.Account;
import bg.tues.paytues.domain.BusinessRuleException;
import bg.tues.paytues.domain.Transaction;
import bg.tues.paytues.repository.AccountRepository;
import bg.tues.paytues.repository.TransactionRepository;
import bg.tues.paytues.repository.UnitOfWork;

import java.time.Clock;
import java.util.List;

/** Решенията на администратора за преводите към други банки. */
public class TransferApprovalService {

    private final TransactionRepository transactions;
    private final AccountRepository accounts;
    private final AdminGuard adminGuard;
    private final UnitOfWork unitOfWork;
    private final Clock clock;

    public TransferApprovalService(TransactionRepository transactions, AccountRepository accounts,
                                   AdminGuard adminGuard, UnitOfWork unitOfWork, Clock clock) {
        this.transactions = transactions;
        this.accounts = accounts;
        this.adminGuard = adminGuard;
        this.unitOfWork = unitOfWork;
        this.clock = clock;
    }

    public List<Transaction> pendingTransfers(long adminId) {
        adminGuard.requireAdmin(adminId);
        return transactions.findPending();
    }

    public void approve(long adminId, long transactionId) {
        adminGuard.requireAdmin(adminId);
        unitOfWork.run(() ->
                transactions.updateDecision(lock(transactionId).approve(adminId, clock.instant())));
    }

    /** При отказ удържаната сума се връща по сметката на наредителя. */
    public void reject(long adminId, long transactionId) {
        adminGuard.requireAdmin(adminId);
        unitOfWork.run(() -> {
            Transaction rejected = lock(transactionId).reject(adminId, clock.instant());
            Account sender = accounts.lockById(rejected.fromAccountId());
            accounts.updateBalance(sender.deposit(rejected.amount()));
            transactions.updateDecision(rejected);
        });
    }

    private Transaction lock(long transactionId) {
        return transactions.lockById(transactionId)
                .orElseThrow(() -> new BusinessRuleException("Няма такъв превод."));
    }
}
