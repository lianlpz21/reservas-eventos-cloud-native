package cl.duoc.cloudnative.documents.controller;

import cl.duoc.cloudnative.documents.model.TicketMetadata;
import cl.duoc.cloudnative.documents.model.TicketRequest;
import cl.duoc.cloudnative.documents.model.TicketStats;
import cl.duoc.cloudnative.documents.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<TicketMetadata> create(
            @Valid @RequestBody TicketRequest request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return ResponseEntity.status(201).body(ticketService.create(request, authorization));
    }

    @GetMapping("/{ticketId}")
    public TicketMetadata get(
            @PathVariable String ticketId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return ticketService.get(ticketId, authorization);
    }

    @GetMapping("/user/{userId}")
    public List<TicketMetadata> byUser(
            @PathVariable String userId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return ticketService.byUser(userId, authorization);
    }

    @GetMapping("/event/{eventId}")
    public List<TicketMetadata> byEvent(
            @PathVariable String eventId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return ticketService.byEvent(eventId, authorization);
    }

    @GetMapping(value = "/{ticketId}/download", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> download(
            @PathVariable String ticketId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return file(ticketService.download(ticketId, authorization), MediaType.APPLICATION_PDF,
                "ticket-" + ticketId + ".pdf");
    }

    @GetMapping(value = "/user/{userId}/download", produces = "application/zip")
    public ResponseEntity<byte[]> downloadByUser(
            @PathVariable String userId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return file(ticketService.downloadByUser(userId, authorization), MediaType.parseMediaType("application/zip"),
                "tickets-usuario-" + userId + ".zip");
    }

    @GetMapping(value = "/event/{eventId}/download", produces = "application/zip")
    public ResponseEntity<byte[]> downloadByEvent(
            @PathVariable String eventId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return file(ticketService.downloadByEvent(eventId, authorization), MediaType.parseMediaType("application/zip"),
                "tickets-evento-" + eventId + ".zip");
    }

    @PutMapping("/{ticketId}")
    public TicketMetadata update(
            @PathVariable String ticketId,
            @Valid @RequestBody TicketRequest request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return ticketService.update(ticketId, request, authorization);
    }

    @DeleteMapping("/{ticketId}")
    public ResponseEntity<Void> delete(
            @PathVariable String ticketId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        ticketService.delete(ticketId, authorization);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/event/{eventId}/statistics")
    public TicketStats statistics(
            @PathVariable String eventId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return ticketService.statistics(eventId, authorization);
    }

    private ResponseEntity<byte[]> file(byte[] body, MediaType type, String filename) {
        return ResponseEntity.ok()
                .contentType(type)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(filename).build().toString())
                .body(body);
    }
}
