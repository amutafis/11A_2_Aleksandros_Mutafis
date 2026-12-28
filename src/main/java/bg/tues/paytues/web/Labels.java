package bg.tues.paytues.web;

import bg.tues.paytues.domain.PaymentRequestStatus;
import bg.tues.paytues.domain.TransactionStatus;
import bg.tues.paytues.service.Direction;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Как стойностите от бизнес логиката изглеждат на екрана. */
final class Labels {

    private static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.of("Europe/Sofia"));

    private Labels() {
    }

    static String of(Instant instant) {
        return DATE_TIME.format(instant);
    }

    static String of(Direction direction) {
        return switch (direction) {
            case INCOMING -> "Входящи";
            case OUTGOING -> "Изходящи";
        };
    }

    static String of(TransactionStatus status) {
        return switch (status) {
            case PENDING -> "Чака одобрение";
            case COMPLETED -> "Изпълнен";
            case REJECTED -> "Отказан";
        };
    }

    static String of(PaymentRequestStatus status) {
        return switch (status) {
            case PENDING -> "Чака плащане";
            case PAID -> "Платена";
            case DECLINED -> "Отказана";
            case CANCELLED -> "Оттеглена";
        };
    }
}
