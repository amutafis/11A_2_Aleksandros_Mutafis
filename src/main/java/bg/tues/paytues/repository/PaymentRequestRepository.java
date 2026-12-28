package bg.tues.paytues.repository;

import bg.tues.paytues.domain.PaymentRequest;

import java.util.List;
import java.util.Optional;

public interface PaymentRequestRepository {

    /** Записва нова заявка и я връща с попълнен id. */
    PaymentRequest add(PaymentRequest request);

    void updateStatus(PaymentRequest request);

    /** Прочита заявката и я заключва до края на текущата {@link UnitOfWork}. */
    Optional<PaymentRequest> lockById(long id);

    /** Заявките, изпратени от потребителя, най-новите първи. */
    List<PaymentRequest> findByRequesterId(long requesterId);

    /** Заявките, които потребителят трябва да плати, най-новите първи. */
    List<PaymentRequest> findByPayerId(long payerId);
}
