package cl.duoc.cloudnative.documents.client;

import cl.duoc.cloudnative.documents.model.TicketMetadata;
import cl.duoc.cloudnative.documents.model.TicketStats;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class StorageClient {

    private final RestClient restClient;

    public StorageClient(RestClient storageRestClient) {
        this.restClient = storageRestClient;
    }

    public TicketMetadata create(TicketMetadata metadata, byte[] pdf, String authorization) {
        MultipartBodyBuilder body = multipart(metadata, pdf);
        return restClient.post()
                .uri("/internal/storage/tickets")
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body.build())
                .retrieve()
                .body(TicketMetadata.class);
    }

    public TicketMetadata update(String ticketId, TicketMetadata metadata, byte[] pdf, String authorization) {
        MultipartBodyBuilder body = multipart(metadata, pdf);
        return restClient.put()
                .uri("/internal/storage/tickets/{ticketId}", ticketId)
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body.build())
                .retrieve()
                .body(TicketMetadata.class);
    }

    public TicketMetadata get(String ticketId, String authorization) {
        return restClient.get()
                .uri("/internal/storage/tickets/{ticketId}", ticketId)
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve()
                .body(TicketMetadata.class);
    }

    public List<TicketMetadata> find(String userId, String eventId, String authorization) {
        return restClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/internal/storage/tickets");
                    if (userId != null) uriBuilder.queryParam("userId", userId);
                    if (eventId != null) uriBuilder.queryParam("eventId", eventId);
                    return uriBuilder.build();
                })
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve()
                .body(new ParameterizedTypeReference<List<TicketMetadata>>() {});
    }

    public byte[] download(String ticketId, String authorization) {
        return restClient.get()
                .uri("/internal/storage/tickets/{ticketId}/pdf", ticketId)
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve()
                .body(byte[].class);
    }

    public void delete(String ticketId, String authorization) {
        restClient.delete()
                .uri("/internal/storage/tickets/{ticketId}", ticketId)
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve()
                .toBodilessEntity();
    }

    public TicketStats statistics(String eventId, String authorization) {
        return restClient.get()
                .uri("/internal/storage/events/{eventId}/statistics", eventId)
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve()
                .body(TicketStats.class);
    }

    private MultipartBodyBuilder multipart(TicketMetadata metadata, byte[] pdf) {
        MultipartBodyBuilder body = new MultipartBodyBuilder();
        body.part("metadata", metadata).contentType(MediaType.APPLICATION_JSON);
        body.part("file", new ByteArrayResource(pdf) {
            @Override
            public String getFilename() {
                return "ticket-" + metadata.ticketId() + ".pdf";
            }
        }).contentType(MediaType.APPLICATION_PDF);
        return body;
    }
}
