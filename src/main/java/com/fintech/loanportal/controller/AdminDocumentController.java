package com.fintech.loanportal.controller;

import com.fintech.loanportal.dto.DocumentResponse;
import com.fintech.loanportal.dto.RejectRequest;
import com.fintech.loanportal.security.CurrentUser;
import com.fintech.loanportal.security.UserPrincipal;
import com.fintech.loanportal.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/applications/{applicationId}/documents")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin: documents")
public class AdminDocumentController {

    private final DocumentService documents;

    public AdminDocumentController(DocumentService documents) {
        this.documents = documents;
    }

    @GetMapping
    @Operation(summary = "List the documents on an application")
    public List<DocumentResponse> list(@PathVariable Long applicationId) {
        return documents.list(applicationId).stream().map(DocumentResponse::from).toList();
    }

    @GetMapping("/{id}/file")
    @Operation(summary = "Download a document. This is recorded in the audit log")
    public ResponseEntity<byte[]> download(
            @PathVariable Long applicationId, @PathVariable Long id, @CurrentUser UserPrincipal admin) {
        return FileResponse.of(documents.download(applicationId, id, admin.getId()));
    }

    @PostMapping("/{id}/accept")
    @Operation(summary = "Accept a document")
    public DocumentResponse accept(
            @PathVariable Long applicationId, @PathVariable Long id, @CurrentUser UserPrincipal admin) {
        return DocumentResponse.from(documents.accept(applicationId, id, admin.getId()));
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "Reject a document with a reason the applicant can read")
    public DocumentResponse reject(
            @PathVariable Long applicationId,
            @PathVariable Long id,
            @Valid @RequestBody RejectRequest request,
            @CurrentUser UserPrincipal admin) {
        return DocumentResponse.from(documents.reject(applicationId, id, request.reason(), admin.getId()));
    }
}
