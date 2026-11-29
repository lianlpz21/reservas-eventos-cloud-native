package cl.duoc.cloudnative.storage.controller;

import cl.duoc.cloudnative.storage.model.TicketMetadata;
import cl.duoc.cloudnative.storage.model.TicketStats;
import cl.duoc.cloudnative.storage.service.S3TicketStorageService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/internal/storage")
public class StorageController {

    private final S3TicketStorageService storageService;

    public StorageController(S3TicketStorageService storageService) {
        this.storageService = storageService;
    }

    @PostMapping(value = "/tickets", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TicketMetadata> create(
            @RequestPart("metadata") TicketMetadata metadata,
            @RequestPart("file") MultipartFile file) throws IOException {
        return ResponseEntity.status(201).body(storageService.save(metadata, file.getBytes()));
    }

    @PutMapping(value = "/tickets/{ticketId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public TicketMetadata update(
            @PathVariable String ticketId,
            @RequestPart("metadata") TicketMetadata metadata,
            @RequestPart("file") MultipartFile file) throws IOException {
        storageService.get(ticketId);
        return storageService.save(metadata, file.getBytes());
    }

    @GetMapping("/tickets/{ticketId}")
    public TicketMetadata get(@PathVariable String ticketId) {
        return storageService.get(ticketId);
    }

    @GetMapping("/tickets")
    public List<TicketMetadata> find(
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String eventId) {
        return storageService.find(userId, eventId);
    }

    @GetMapping(value = "/tickets/{ticketId}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> download(@PathVariable String ticketId) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("ticket-" + ticketId + ".pdf").build().toString())
                .body(storageService.download(ticketId));
    }

    @DeleteMapping("/tickets/{ticketId}")
    public ResponseEntity<Void> delete(@PathVariable String ticketId) {
        storageService.delete(ticketId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/events/{eventId}/statistics")
    public TicketStats statistics(@PathVariable String eventId) {
        return storageService.statistics(eventId);
    }
}
