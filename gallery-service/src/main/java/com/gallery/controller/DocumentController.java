package com.gallery.controller;

import com.gallery.annotation.CurrentUser;
import com.gallery.pdf.ExportedDocumentService;
import com.gallery.pdf.PdfDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DocumentController {
    private final PdfDocumentService documents;
    private final ExportedDocumentService exports;

    @GetMapping("/albums/{id}/pdf")
    public ResponseEntity<byte[]> albumCard(@PathVariable Long id, @CurrentUser String username) {
        return pdf(documents.albumCard(id, username), "album-" + id + ".pdf");
    }

    @GetMapping("/reports/photos.pdf")
    public ResponseEntity<byte[]> photosReport() {
        return pdf(documents.photosReport(), "photos-report.pdf");
    }

    @PostMapping("/albums/{id}/certificate")
    public ResponseEntity<byte[]> albumCertificate(@PathVariable Long id,
                                                   @RequestHeader("Idempotency-Key") String key,
                                                   @CurrentUser String username) {
        ExportedDocumentService.Result result = exports.albumCertificate(id, username, key);
        return ResponseEntity.ok()
                .header("X-Idempotent-Replay", String.valueOf(result.replay()))
                .headers(headers("album-" + id + "-certificate.pdf"))
                .contentType(MediaType.APPLICATION_PDF)
                .body(result.content());
    }

    private ResponseEntity<byte[]> pdf(byte[] content, String fileName) {
        return ResponseEntity.ok().headers(headers(fileName)).contentType(MediaType.APPLICATION_PDF).body(content);
    }

    private HttpHeaders headers(String fileName) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.inline().filename(fileName).build());
        return headers;
    }
}
