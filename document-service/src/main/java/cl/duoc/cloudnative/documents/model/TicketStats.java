package cl.duoc.cloudnative.documents.model;

import java.math.BigDecimal;

public record TicketStats(
        String eventId,
        long reservations,
        long confirmedReservations,
        BigDecimal totalSales
) {
}
