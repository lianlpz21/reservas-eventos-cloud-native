package cl.duoc.cloudnative.documents.service;

import cl.duoc.cloudnative.documents.client.StorageClient;
import cl.duoc.cloudnative.documents.model.TicketMetadata;
import cl.duoc.cloudnative.documents.model.TicketRequest;
import cl.duoc.cloudnative.documents.model.TicketStats;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class TicketService {

    private final StorageClient storageClient;
    private final PdfTicketService pdfTicketService;

    public TicketService(StorageClient storageClient, PdfTicketService pdfTicketService) {
        this.storageClient = storageClient;
        this.pdfTicketService = pdfTicketService;
    }

    public TicketMetadata create(TicketRequest request, String authorization) {
        Instant now = Instant.now();
        TicketMetadata metadata = new TicketMetadata(
                UUID.randomUUID().toString(),
                request.userId(),
                request.userName(),
                request.eventId(),
                request.eventName(),
                request.eventDate(),
                request.price(),
                request.normalizedStatus(),
                now,
                now,
                null,
                null
        );
        return storageClient.create(metadata, pdfTicketService.generate(metadata), authorization);
    }

    public TicketMetadata update(String ticketId, TicketRequest request, String authorization) {
        TicketMetadata current = storageClient.get(ticketId, authorization);
        TicketMetadata updated = new TicketMetadata(
                ticketId,
                request.userId(),
                request.userName(),
                request.eventId(),
                request.eventName(),
                request.eventDate(),
                request.price(),
                request.normalizedStatus(),
                current.createdAt(),
                Instant.now(),
                current.pdfKey(),
                current.metadataKey()
        );
        return storageClient.update(ticketId, updated, pdfTicketService.generate(updated), authorization);
    }

    public TicketMetadata get(String ticketId, String authorization) {
        return storageClient.get(ticketId, authorization);
    }

    public List<TicketMetadata> byUser(String userId, String authorization) {
        return storageClient.find(userId, null, authorization);
    }

    public List<TicketMetadata> byEvent(String eventId, String authorization) {
        return storageClient.find(null, eventId, authorization);
    }

    public byte[] download(String ticketId, String authorization) {
        return storageClient.download(ticketId, authorization);
    }

    public byte[] downloadByUser(String userId, String authorization) {
        return zip(byUser(userId, authorization), authorization, "usuario-" + userId);
    }

    public byte[] downloadByEvent(String eventId, String authorization) {
        return zip(byEvent(eventId, authorization), authorization, "evento-" + eventId);
    }

    public void delete(String ticketId, String authorization) {
        storageClient.delete(ticketId, authorization);
    }

    public TicketStats statistics(String eventId, String authorization) {
        return storageClient.statistics(eventId, authorization);
    }

    private byte[] zip(List<TicketMetadata> tickets, String authorization, String label) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             ZipOutputStream zip = new ZipOutputStream(out)) {
            for (TicketMetadata ticket : tickets) {
                zip.putNextEntry(new ZipEntry("ticket-" + ticket.ticketId() + ".pdf"));
                zip.write(storageClient.download(ticket.ticketId(), authorization));
                zip.closeEntry();
            }
            zip.finish();
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("No fue posible crear el ZIP de " + label, ex);
        }
    }
}
