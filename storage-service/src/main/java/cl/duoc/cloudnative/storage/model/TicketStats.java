package cl.duoc.cloudnative.storage.model;

import java.math.BigDecimal;

public record TicketStats(
        String eventId,
        long reservations,
        long confirmedReservations,
        BigDecimal totalSales
) {
}
