package com.fintech.loanportal.entity;

import com.fintech.loanportal.exception.ConflictException;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;

/** Describes an uploaded file. The bytes are in document_files and are read only for a download. */
@Entity
@Table(name = "documents")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", updatable = false)
    private LoanApplication application;

    @Enumerated(EnumType.STRING)
    private DocumentType documentType;

    private String fileName;

    private String contentType;

    private int sizeBytes;

    @Enumerated(EnumType.STRING)
    private DocumentStatus status = DocumentStatus.WAITING;

    private String rejectReason;

    private Instant uploadedAt = Instant.now();

    private Instant checkedAt;

    @Version
    private long version;

    protected Document() {
    }

    public Document(
            LoanApplication application, DocumentType documentType, String fileName, String contentType, int sizeBytes) {
        this.application = application;
        this.documentType = documentType;
        this.fileName = fileName;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
    }

    public void accept() {
        check(DocumentStatus.ACCEPTED);
    }

    public void reject(String reason) {
        check(DocumentStatus.REJECTED);
        this.rejectReason = reason;
    }

    private void check(DocumentStatus result) {
        if (status != DocumentStatus.WAITING) {
            throw new ConflictException("This document is already " + status.name().toLowerCase() + ".");
        }
        this.status = result;
        this.checkedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public LoanApplication getApplication() {
        return application;
    }

    public DocumentType getDocumentType() {
        return documentType;
    }

    public String getFileName() {
        return fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public int getSizeBytes() {
        return sizeBytes;
    }

    public DocumentStatus getStatus() {
        return status;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }

    public Instant getCheckedAt() {
        return checkedAt;
    }
}
