package com.fintech.loanportal.controller;

import com.fintech.loanportal.dto.DocumentResponse;
import com.fintech.loanportal.entity.DocumentType;
import com.fintech.loanportal.security.CurrentUser;
import com.fintech.loanportal.security.UserPrincipal;
import com.fintech.loanportal.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/applications/{applicationId}/documents")
@PreAuthorize("hasRole('USER')")
@Tag(name = "Documents")
public class DocumentController {

    private final DocumentService documents;

    public DocumentController(DocumentService documents) {
        this.documents = documents;
    }

    @GetMapping
    @Operation(summary = "List the documents on one of your applications")
    public List<DocumentResponse> list(@PathVariable Long applicationId, @CurrentUser UserPrincipal user) {
        return documents.listForUser(applicationId, user.getId()).stream().map(DocumentResponse::from).toList();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Upload a PDF, JPG or PNG of up to 10 MB")
    public DocumentResponse upload(
            @PathVariable Long applicationId,
            @RequestParam DocumentType type,
            @RequestParam MultipartFile file,
            @CurrentUser UserPrincipal user) throws IOException {
        return DocumentResponse.from(documents.upload(
                applicationId, user.getId(), type, file.getOriginalFilename(), file.getBytes()));
    }

    @GetMapping("/{id}/file")
    @Operation(summary = "Download a document")
    public ResponseEntity<byte[]> download(
            @PathVariable Long applicationId, @PathVariable Long id, @CurrentUser UserPrincipal user) {
        return FileResponse.of(documents.downloadForUser(applicationId, id, user.getId()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove a document that has not been accepted")
    public void remove(@PathVariable Long applicationId, @PathVariable Long id, @CurrentUser UserPrincipal user) {
        documents.remove(applicationId, id, user.getId());
    }
}
