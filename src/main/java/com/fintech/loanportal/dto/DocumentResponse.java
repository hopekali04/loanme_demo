package com.fintech.loanportal.dto;

import com.fintech.loanportal.entity.Document;
import com.fintech.loanportal.entity.DocumentStatus;
import com.fintech.loanportal.entity.DocumentType;
import java.time.Instant;

public record DocumentResponse(
        Long id,
        DocumentType type,
        String fileName,
        int sizeBytes,
        DocumentStatus status,
        String rejectReason,
        Instant uploadedAt,
        Instant checkedAt) {

    public static DocumentResponse from(Document document) {
        return new DocumentResponse(
                document.getId(),
                document.getDocumentType(),
                document.getFileName(),
                document.getSizeBytes(),
                document.getStatus(),
                document.getRejectReason(),
                document.getUploadedAt(),
                document.getCheckedAt());
    }
}
