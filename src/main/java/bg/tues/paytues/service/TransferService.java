package bg.tues.paytues.service;

import bg.tues.paytues.domain.BusinessRuleException;
import bg.tues.paytues.domain.Description;
import bg.tues.paytues.domain.Iban;
import bg.tues.paytues.domain.Money;
import bg.tues.paytues.domain.Transaction;
import bg.tues.paytues.domain.User;
import bg.tues.paytues.repository.UnitOfWork;

import java.util.List;

/** Приема нареждания за превод и избира как да бъдат изпълнени според получателя. */
public class TransferService {

    private final ClientDirectory clients;
    private final List<TransferMethod> transferMethods;
    private final UnitOfWork unitOfWork;

    public TransferService(ClientDirectory clients, List<TransferMethod> transferMethods, UnitOfWork unitOfWork) {
        this.clients = clients;
        this.transferMethods = List.copyOf(transferMethods);
        this.unitOfWork = unitOfWork;
    }

    public Transaction transfer(long senderId, Iban recipient, Money amount, Description description) {
        amount.requirePositive();
        return unitOfWork.execute(() -> {
            User sender = clients.requireActive(senderId);
            long fromAccountId = clients.accountOf(sender.id()).id();
            return methodFor(recipient).execute(new TransferOrder(fromAccountId, recipient, amount, description));
        });
    }

    private TransferMethod methodFor(Iban recipient) {
        return transferMethods.stream()
                .filter(method -> method.supports(recipient))
                .findFirst()
                .orElseThrow(() -> new BusinessRuleException("Преводи към този IBAN не се поддържат."));
    }
}
