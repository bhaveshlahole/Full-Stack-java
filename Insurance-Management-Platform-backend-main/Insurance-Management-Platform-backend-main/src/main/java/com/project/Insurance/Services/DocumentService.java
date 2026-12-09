package com.project.Insurance.Services;

import com.project.Insurance.Entity.Claim;
import com.project.Insurance.Entity.Customer;
import com.project.Insurance.Entity.Document;
import com.project.Insurance.Entity.User;
import com.project.Insurance.Enum.DocumentCategory;
import com.project.Insurance.Enum.Role;
import com.project.Insurance.Repository.ClaimRepository;
import com.project.Insurance.Repository.CustomerRepository;
import com.project.Insurance.Repository.DocumentRepository;
import com.project.Insurance.Security.AccessService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final CustomerRepository customerRepository;
    private final ClaimRepository claimRepository;
    private final AccessService accessService;
    private final AuditActivityService auditActivityService;
    private final NotificationService notificationService;
    private final Path uploadPath;

    public DocumentService(
            DocumentRepository documentRepository,
            CustomerRepository customerRepository,
            ClaimRepository claimRepository,
            AccessService accessService,
            AuditActivityService auditActivityService,
            NotificationService notificationService,
            @Value("${app.upload-dir:uploads}") String uploadDirectory)
            throws IOException {

        this.documentRepository = documentRepository;
        this.customerRepository = customerRepository;
        this.claimRepository = claimRepository;
        this.accessService = accessService;
        this.auditActivityService = auditActivityService;
        this.notificationService = notificationService;

        this.uploadPath = Paths.get(uploadDirectory)
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(this.uploadPath);
    }

    public Document upload(
            MultipartFile file,
            Long customerId,
            Long claimId,
            String category) {

    	if (file.isEmpty()) {
    	    throw new IllegalArgumentException("Please select a file");
    	}

    	if (file.getSize() > 5 * 1024 * 1024) {
    	    throw new IllegalArgumentException(
    	            "File size must not exceed 5 MB"
    	    );
    	}

    	String contentType = file.getContentType();

    	if (contentType == null ||
    	        !(contentType.equals("application/pdf")
    	                || contentType.equals("image/jpeg")
    	                || contentType.equals("image/png"))) {

    	    throw new IllegalArgumentException(
    	            "Only PDF, JPG, JPEG, and PNG files are allowed"
    	    );
    	}

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        User currentUser = accessService.getCurrentUser();
        if (currentUser.getRole() == Role.CUSTOMER
                && (customer.getUser() == null
                    || !customer.getUser().getId().equals(currentUser.getId()))) {
            throw new AccessDeniedException("You can only upload documents for yourself");
        }

        Claim claim = null;

        if (claimId != null) {
            claim = claimRepository.findById(claimId)
                    .orElseThrow(() ->
                            new RuntimeException("Claim not found"));
        }

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null) {
            throw new RuntimeException("Invalid file name");
        }

        String storedName = UUID.randomUUID() + "_" + originalFileName;

        try {
            Files.copy(
                    file.getInputStream(),
                    uploadPath.resolve(storedName),
                    StandardCopyOption.REPLACE_EXISTING
            );
        } catch (IOException e) {
            throw new RuntimeException("File upload failed");
        }

        Document document = new Document();
        document.setCustomer(customer);
        document.setClaim(claim);
        document.setFileName(originalFileName);
        document.setStoredName(storedName);
        document.setFilePath(uploadPath.resolve(storedName).toString());
        document.setContentType(file.getContentType());

        document.setCategory(
                DocumentCategory.valueOf(category.toUpperCase())
        );

        return documentRepository.save(document);
    }

    public List<Document> getAll() {
        return documentRepository.findAll();
    }

    public List<Document> getAllForCurrentUser() {
        User currentUser = accessService.getCurrentUser();
        if (currentUser.getRole() != Role.CUSTOMER) {
            return documentRepository.findAll();
        }
        return customerRepository.findByUserId(currentUser.getId())
                .map(customer -> documentRepository.findByCustomerId(customer.getId()))
                .orElseThrow(() -> new RuntimeException("No customer profile is linked to this account. Please contact support."));
    }

    public List<Document> getByCustomerId(Long customerId) {
        return documentRepository.findByCustomerId(customerId);
    }

    public ResponseEntity<Resource> download(Long id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Document not found"));

        Resource resource = new FileSystemResource(document.getFilePath());

        if (!resource.exists()) {
            throw new RuntimeException("File not found on server");
        }

        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;

        if (document.getContentType() != null) {
            mediaType = MediaType.parseMediaType(
                    document.getContentType()
            );
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" +
                                document.getFileName() + "\""
                )
                .body(resource);
    }

    public Document verify(Long id, boolean approved, String notes) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Document not found"));

        document.setVerified(approved);
        document.setVerificationNotes(notes);
        document.setVerifiedBy(accessService.getCurrentUser());
        document.setVerifiedAt(java.time.LocalDateTime.now());

        Document saved = documentRepository.save(document);

        auditActivityService.record(
                accessService.getCurrentUser(),
                approved ? "DOCUMENT_VERIFIED" : "DOCUMENT_REJECTED",
                "DOCUMENT",
                saved.getId(),
                "Document " + saved.getFileName() +
                        (approved ? " verified" : " rejected")
        );

        if (saved.getCustomer() != null && saved.getCustomer().getUser() != null) {
            notificationService.create(saved.getCustomer().getUser(),
                    approved ? "Document Verified" : "Document Rejected",
                    "Your document " + saved.getFileName() + " was "
                            + (approved ? "verified successfully" : "rejected"
                            + (notes != null ? ": " + notes : "")));
        }

        return saved;
    }

    public void delete(Long id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Document not found"));

        try {
            Files.deleteIfExists(Paths.get(document.getFilePath()));
        } catch (IOException e) {
            throw new RuntimeException("File delete failed");
        }

        documentRepository.delete(document);
    }
}