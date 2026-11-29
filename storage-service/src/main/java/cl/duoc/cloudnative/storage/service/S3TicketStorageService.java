package cl.duoc.cloudnative.storage.service;

import cl.duoc.cloudnative.storage.model.TicketMetadata;
import cl.duoc.cloudnative.storage.model.TicketStats;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class S3TicketStorageService {

    private final S3Client s3;
    private final ObjectMapper objectMapper;
    private final String bucket;

    public S3TicketStorageService(S3Client s3,
                                  ObjectMapper objectMapper,
                                  @Value("${app.s3.bucket}") String bucket) {
        this.s3 = s3;
        this.objectMapper = objectMapper;
        this.bucket = bucket;
    }

    public TicketMetadata save(TicketMetadata metadata, byte[] pdf) {
        String pdfKey = pdfKey(metadata.ticketId());
        String metadataKey = metadataKey(metadata.ticketId());
        TicketMetadata stored = new TicketMetadata(
                metadata.ticketId(), metadata.userId(), metadata.userName(),
                metadata.eventId(), metadata.eventName(), metadata.eventDate(),
                metadata.price(), metadata.status(), metadata.createdAt(), metadata.updatedAt(),
                pdfKey, metadataKey);

        s3.putObject(PutObjectRequest.builder()
                        .bucket(bucket)
                        .key(pdfKey)
                        .contentType("application/pdf")
                        .build(),
                RequestBody.fromBytes(pdf));

        s3.putObject(PutObjectRequest.builder()
                        .bucket(bucket)
                        .key(metadataKey)
                        .contentType("application/json")
                        .build(),
                RequestBody.fromBytes(toJson(stored)));

        return stored;
    }

    public TicketMetadata get(String ticketId) {
        try {
            ResponseBytes<GetObjectResponse> data = s3.getObjectAsBytes(GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(metadataKey(ticketId))
                    .build());
            return objectMapper.readValue(data.asByteArray(), TicketMetadata.class);
        } catch (NoSuchKeyException ex) {
            throw notFound(ticketId);
        } catch (S3Exception ex) {
            if (ex.statusCode() == 404) throw notFound(ticketId);
            throw ex;
        } catch (IOException ex) {
            throw new IllegalStateException("No fue posible leer los metadatos del ticket", ex);
        }
    }

    public byte[] download(String ticketId) {
        try {
            return s3.getObjectAsBytes(GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(pdfKey(ticketId))
                    .build()).asByteArray();
        } catch (NoSuchKeyException ex) {
            throw notFound(ticketId);
        } catch (S3Exception ex) {
            if (ex.statusCode() == 404) throw notFound(ticketId);
            throw ex;
        }
    }

    public List<TicketMetadata> find(String userId, String eventId) {
        List<TicketMetadata> result = new ArrayList<>();
        ListObjectsV2Request request = ListObjectsV2Request.builder()
                .bucket(bucket)
                .prefix("tickets/")
                .build();

        for (ListObjectsV2Response page : s3.listObjectsV2Paginator(request)) {
            for (S3Object object : page.contents()) {
                if (!object.key().endsWith("/metadata.json")) continue;
                TicketMetadata metadata = readMetadata(object.key());
                if (userId != null && !userId.equals(metadata.userId())) continue;
                if (eventId != null && !eventId.equals(metadata.eventId())) continue;
                result.add(metadata);
            }
        }

        result.sort(Comparator.comparing(TicketMetadata::createdAt));
        return result;
    }

    public void delete(String ticketId) {
        get(ticketId);
        s3.deleteObjects(DeleteObjectsRequest.builder()
                .bucket(bucket)
                .delete(Delete.builder()
                        .objects(
                                ObjectIdentifier.builder().key(pdfKey(ticketId)).build(),
                                ObjectIdentifier.builder().key(metadataKey(ticketId)).build())
                        .build())
                .build());
    }

    public TicketStats statistics(String eventId) {
        List<TicketMetadata> tickets = find(null, eventId);
        long confirmed = tickets.stream()
                .filter(ticket -> !"CANCELLED".equalsIgnoreCase(ticket.status()))
                .count();
        BigDecimal total = tickets.stream()
                .filter(ticket -> !"CANCELLED".equalsIgnoreCase(ticket.status()))
                .map(TicketMetadata::price)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new TicketStats(eventId, tickets.size(), confirmed, total);
    }

    private TicketMetadata readMetadata(String key) {
        try {
            byte[] data = s3.getObjectAsBytes(GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(key)
                    .build()).asByteArray();
            return objectMapper.readValue(data, TicketMetadata.class);
        } catch (IOException ex) {
            throw new IllegalStateException("No fue posible leer " + key, ex);
        }
    }

    private byte[] toJson(TicketMetadata metadata) {
        try {
            return objectMapper.writeValueAsBytes(metadata);
        } catch (IOException ex) {
            throw new IllegalStateException("No fue posible serializar los metadatos", ex);
        }
    }

    private String pdfKey(String ticketId) {
        return "tickets/" + ticketId + "/ticket.pdf";
    }

    private String metadataKey(String ticketId) {
        return "tickets/" + ticketId + "/metadata.json";
    }

    private ResponseStatusException notFound(String ticketId) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket no encontrado: " + ticketId);
    }
}
