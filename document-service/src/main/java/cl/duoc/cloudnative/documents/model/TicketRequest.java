package cl.duoc.cloudnative.documents.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TicketRequest(
        @NotBlank String userId,
        @NotBlank String userName,
        @NotBlank String eventId,
        @NotBlank String eventName,
        @NotNull LocalDate eventDate,
        @NotNull @PositiveOrZero BigDecimal price,
        String status
) {
    public String normalizedStatus() {
        return status == null || status.isBlank() ? "CONFIRMED" : status.trim().toUpperCase();
    }
}
