package bg.tues.paytues.web;

import bg.tues.paytues.domain.PaymentRequest;
import bg.tues.paytues.domain.PaymentRequestStatus;

import java.util.List;

/** Заявка за плащане във вида, в който се показва. */
record PaymentRequestView(long id, String date, String requester, String payer, String description,
                          String amount, boolean pending, String status, String statusStyle) {

    static List<PaymentRequestView> listOf(List<PaymentRequest> requests) {
        return requests.stream().map(PaymentRequestView::of).toList();
    }

    static PaymentRequestView of(PaymentRequest request) {
        return new PaymentRequestView(
                request.id(),
                Labels.of(request.createdAt()),
                request.requesterName(),
                request.payerName(),
                request.description().text(),
                request.amount().toString(),
                request.status() == PaymentRequestStatus.PENDING,
                Labels.of(request.status()),
                request.status().name().toLowerCase());
    }
}
