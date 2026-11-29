package cl.duoc.cloudnative.documents.service;

import cl.duoc.cloudnative.documents.model.TicketMetadata;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class PdfTicketService {

    public byte[] generate(TicketMetadata ticket) {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                float y = 760;
                content.beginText();
                content.setFont(PDType1Font.HELVETICA_BOLD, 20);
                content.newLineAtOffset(60, y);
                content.showText("Ticket de Reserva de Evento");
                content.endText();

                y -= 55;
                y = writeLine(content, "Ticket ID: " + ticket.ticketId(), y, true);
                y = writeLine(content, "Usuario: " + ticket.userName() + " (" + ticket.userId() + ")", y, false);
                y = writeLine(content, "Evento: " + ticket.eventName() + " (" + ticket.eventId() + ")", y, false);
                y = writeLine(content, "Fecha del evento: " + ticket.eventDate(), y, false);
                y = writeLine(content, "Precio: $" + ticket.price(), y, false);
                y = writeLine(content, "Estado: " + ticket.status(), y, false);
                writeLine(content, "Generado: " + ticket.createdAt(), y, false);
            }

            document.save(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("No fue posible generar el PDF del ticket", ex);
        }
    }

    private float writeLine(PDPageContentStream content, String text, float y, boolean bold) throws IOException {
        content.beginText();
        content.setFont(bold ? PDType1Font.HELVETICA_BOLD : PDType1Font.HELVETICA, 12);
        content.newLineAtOffset(60, y);
        content.showText(safe(text));
        content.endText();
        return y - 28;
    }

    private String safe(String value) {
        return value == null ? "" : value.replaceAll("[^\\x20-\\x7E]", "?");
    }
}
