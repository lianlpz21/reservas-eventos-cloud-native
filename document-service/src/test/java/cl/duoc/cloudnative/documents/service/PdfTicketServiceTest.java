package cl.duoc.cloudnative.documents.service;

import cl.duoc.cloudnative.documents.model.TicketMetadata;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class PdfTicketServiceTest {

    @Test
    void generaPdfValido() {
        TicketMetadata ticket = new TicketMetadata(
                "T-1", "USR001", "Usuario Demo", "EVT001", "Evento Demo",
                LocalDate.of(2026, 12, 20), new BigDecimal("35000"), "CONFIRMED",
                Instant.now(), Instant.now(), null, null);

        byte[] pdf = new PdfTicketService().generate(ticket);

        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 4)).isEqualTo("%PDF");
    }
}
