package bg.tues.paytues.service;

import bg.tues.paytues.domain.BusinessRuleException;
import bg.tues.paytues.domain.Description;
import bg.tues.paytues.domain.Iban;
import bg.tues.paytues.domain.Money;
import bg.tues.paytues.domain.PaymentRequest;
import bg.tues.paytues.domain.Transaction;
import bg.tues.paytues.domain.User;
import bg.tues.paytues.repository.PaymentRequestRepository;
import bg.tues.paytues.repository.UnitOfWork;

import java.time.Clock;
import java.util.List;

/** Заявки за плащане между клиенти. */
public class PaymentRequestService {

    private final PaymentRequestRepository requests;
    private final ClientDirectory clients;
    private final TransferService transferService;
    private final UnitOfWork unitOfWork;
    private final Clock clock;

    public PaymentRequestService(PaymentRequestRepository requests, ClientDirectory clients,
                                 TransferService transferService, UnitOfWork unitOfWork, Clock clock) {
        this.requests = requests;
        this.clients = clients;
        this.transferService = transferService;
        this.unitOfWork = unitOfWork;
        this.clock = clock;
    }

    public PaymentRequest request(long requesterId, String payerEmail, Money amount, Description description) {
        User requester = clients.requireActive(requesterId);
        User payer = clients.requireByEmail(payerEmail);
        return requests.add(PaymentRequest.create(requester, payer, amount, description, clock.instant()));
    }

    /** Преводът и смяната на статуса са едно цяло: няма платена заявка без превод и обратно. */
    public void pay(long payerId, long requestId) {
        unitOfWork.run(() -> {
            PaymentRequest request = lockForPayer(payerId, requestId);
            request.requirePending();
            Iban requesterIban = clients.accountOf(request.requesterId()).iban();
            Transaction payment = transferService.transfer(
                    payerId, requesterIban, request.amount(), request.description());
            requests.updateStatus(request.payWith(payment.id()));
        });
    }

    public void decline(long payerId, long requestId) {
        unitOfWork.run(() -> {
            clients.requireActive(payerId);
            requests.updateStatus(lockForPayer(payerId, requestId).decline());
        });
    }

    public void cancel(long requesterId, long requestId) {
        unitOfWork.run(() -> {
            clients.requireActive(requesterId);
            requests.updateStatus(lockForRequester(requesterId, requestId).cancel());
        });
    }

    public List<PaymentRequest> receivedBy(long userId) {
        return requests.findByPayerId(userId);
    }

    public List<PaymentRequest> sentBy(long userId) {
        return requests.findByRequesterId(userId);
    }

    private PaymentRequest lockForPayer(long payerId, long requestId) {
        return requests.lockById(requestId)
                .filter(request -> request.payerId() == payerId)
                .orElseThrow(PaymentRequestService::requestNotFound);
    }

    private PaymentRequest lockForRequester(long requesterId, long requestId) {
        return requests.lockById(requestId)
                .filter(request -> request.requesterId() == requesterId)
                .orElseThrow(PaymentRequestService::requestNotFound);
    }

    private static BusinessRuleException requestNotFound() {
        return new BusinessRuleException("Няма такава заявка за плащане.");
    }
}
