package bg.tues.paytues.support;

import bg.tues.paytues.domain.PaymentRequest;
import bg.tues.paytues.repository.PaymentRequestRepository;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public class InMemoryPaymentRequestRepository implements PaymentRequestRepository {

    private final Map<Long, PaymentRequest> requests = new LinkedHashMap<>();

    @Override
    public PaymentRequest add(PaymentRequest request) {
        PaymentRequest saved = request.withId(requests.size() + 1);
        requests.put(saved.id(), saved);
        return saved;
    }

    @Override
    public void updateStatus(PaymentRequest request) {
        requests.put(request.id(), request);
    }

    @Override
    public Optional<PaymentRequest> lockById(long id) {
        return Optional.ofNullable(requests.get(id));
    }

    @Override
    public List<PaymentRequest> findByRequesterId(long requesterId) {
        return newestFirst(request -> request.requesterId() == requesterId);
    }

    @Override
    public List<PaymentRequest> findByPayerId(long payerId) {
        return newestFirst(request -> request.payerId() == payerId);
    }

    private List<PaymentRequest> newestFirst(Predicate<PaymentRequest> condition) {
        return requests.values().stream()
                .filter(condition)
                .sorted(Comparator.comparing(PaymentRequest::id).reversed())
                .toList();
    }
}
