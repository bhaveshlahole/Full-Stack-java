package com.project.Insurance.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import com.project.Insurance.Entity.Document;
import com.project.Insurance.Services.DocumentService;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin("*")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Document> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam Long customerId,
            @RequestParam(required = false) Long claimId,
            @RequestParam(defaultValue = "GENERAL") String category) {

        return ResponseEntity.ok(
                documentService.upload(file, customerId, claimId, category)
        );
    }

    @GetMapping
    public ResponseEntity<List<Document>> getAll() {
        return ResponseEntity.ok(documentService.getAllForCurrentUser());
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Document>> getByCustomer(
            @PathVariable Long customerId) {
        return ResponseEntity.ok(documentService.getByCustomerId(customerId));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        return documentService.download(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@accessService.canAccessDocument(#id)")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        documentService.delete(id);
        return ResponseEntity.ok("Document deleted successfully");
    }

    @PutMapping("/{id}/verify")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<Document> verify(
            @PathVariable Long id,
            @RequestParam boolean approved,
            @RequestParam(required = false) String notes) {

        return ResponseEntity.ok(
                documentService.verify(id, approved, notes)
        );
    }
}