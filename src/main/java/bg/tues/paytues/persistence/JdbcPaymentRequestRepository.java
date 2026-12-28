package bg.tues.paytues.persistence;

import bg.tues.paytues.domain.Description;
import bg.tues.paytues.domain.Money;
import bg.tues.paytues.domain.PaymentRequest;
import bg.tues.paytues.domain.PaymentRequestStatus;
import bg.tues.paytues.repository.PaymentRequestRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcPaymentRequestRepository implements PaymentRequestRepository {

    private static final String SELECT = """
            SELECT r.id, r.requester_id, requester.full_name AS requester_name,
                   r.payer_id, payer.full_name AS payer_name,
                   r.amount, r.description, r.status, r.created_at, r.transaction_id
            FROM payment_requests r
            JOIN users requester ON requester.id = r.requester_id
            JOIN users payer ON payer.id = r.payer_id
            """;
    private static final String NEWEST_FIRST = " ORDER BY r.created_at DESC, r.id DESC";

    private final Database database;

    public JdbcPaymentRequestRepository(Database database) {
        this.database = database;
    }

    @Override
    public PaymentRequest add(PaymentRequest request) {
        long id = database.insert("""
                INSERT INTO payment_requests (requester_id, payer_id, amount, description, status, created_at)
                VALUES (?, ?, ?, ?, ?, ?) RETURNING id
                """, request.requesterId(), request.payerId(), request.amount().amount(),
                request.description().text(), request.status().name(), SqlTime.toSql(request.createdAt()));
        return request.withId(id);
    }

    @Override
    public void updateStatus(PaymentRequest request) {
        database.update("UPDATE payment_requests SET status = ?, transaction_id = ? WHERE id = ?",
                request.status().name(), request.transactionId(), request.id());
    }

    @Override
    public Optional<PaymentRequest> lockById(long id) {
        return database.queryOne(SELECT + "WHERE r.id = ? FOR UPDATE OF r",
                JdbcPaymentRequestRepository::toPaymentRequest, id);
    }

    @Override
    public List<PaymentRequest> findByRequesterId(long requesterId) {
        return database.query(SELECT + "WHERE r.requester_id = ?" + NEWEST_FIRST,
                JdbcPaymentRequestRepository::toPaymentRequest, requesterId);
    }

    @Override
    public List<PaymentRequest> findByPayerId(long payerId) {
        return database.query(SELECT + "WHERE r.payer_id = ?" + NEWEST_FIRST,
                JdbcPaymentRequestRepository::toPaymentRequest, payerId);
    }

    private static PaymentRequest toPaymentRequest(ResultSet row) throws SQLException {
        return new PaymentRequest(
                row.getLong("id"),
                row.getLong("requester_id"),
                row.getString("requester_name"),
                row.getLong("payer_id"),
                row.getString("payer_name"),
                new Money(row.getBigDecimal("amount")),
                new Description(row.getString("description")),
                PaymentRequestStatus.valueOf(row.getString("status")),
                SqlTime.read(row, "created_at"),
                row.getObject("transaction_id", Long.class));
    }
}
