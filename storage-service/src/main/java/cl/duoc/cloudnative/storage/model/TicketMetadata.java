package cl.duoc.cloudnative.storage.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record TicketMetadata(
        String ticketId,
        String userId,
        String userName,
        String eventId,
        String eventName,
        LocalDate eventDate,
        BigDecimal price,
        String status,
        Instant createdAt,
        Instant updatedAt,
        String pdfKey,
        String metadataKey
) {
}
