package com.fintech.loanportal.service;

import com.fintech.loanportal.entity.Document;
import com.fintech.loanportal.entity.DocumentStatus;
import com.fintech.loanportal.entity.DocumentType;
import com.fintech.loanportal.entity.LoanApplication;
import com.fintech.loanportal.exception.ConflictException;
import com.fintech.loanportal.exception.InvalidFieldException;
import com.fintech.loanportal.exception.NotFoundException;
import com.fintech.loanportal.notification.Notifications;
import com.fintech.loanportal.repository.DocumentRepository;
import com.fintech.loanportal.repository.LoanApplicationRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DocumentService {

    private static final int MAX_PER_APPLICATION = 10;
    private static final int MAX_NAME_LENGTH = 150;

    private final DocumentRepository documents;
    private final LoanApplicationRepository applications;
    private final AuditService audit;
    private final Notifications notifications;

    public DocumentService(
            DocumentRepository documents,
            LoanApplicationRepository applications,
            AuditService audit,
            Notifications notifications) {
        this.documents = documents;
        this.applications = applications;
        this.audit = audit;
        this.notifications = notifications;
    }

    public record Download(String fileName, String contentType, byte[] content) {
    }

    @Transactional(readOnly = true)
    public List<Document> listForUser(Long applicationId, Long userId) {
        return documents.findByApplicationIdOrderByUploadedAt(ownApplication(applicationId, userId).getId());
    }

    @Transactional(readOnly = true)
    public List<Document> list(Long applicationId) {
        return documents.findByApplicationIdOrderByUploadedAt(applicationId);
    }

    public Document upload(Long applicationId, Long userId, DocumentType type, String fileName, byte[] content) {
        LoanApplication application = ownApplication(applicationId, userId);
        requireOpen(application);
        FileType fileType = FileType.of(content)
                .orElseThrow(() -> new InvalidFieldException("file", "Choose a PDF, JPG or PNG file"));
        if (documents.countByApplicationId(applicationId) >= MAX_PER_APPLICATION) {
            throw new ConflictException(
                    "An application can have %d documents. Remove one first.".formatted(MAX_PER_APPLICATION));
        }

        Document document = documents.saveAndFlush(new Document(
                application, type, cleanName(fileName), fileType.contentType(), content.length));
        documents.saveContent(document.getId(), content);
        audit.record("DOCUMENT_UPLOADED", describe("Uploaded", document), userId, applicationId);
        return document;
    }

    public void remove(Long applicationId, Long documentId, Long userId) {
        Document document = find(ownApplication(applicationId, userId).getId(), documentId);
        requireOpen(document.getApplication());
        if (document.getStatus() == DocumentStatus.ACCEPTED) {
            throw new ConflictException("An accepted document cannot be removed.");
        }
        documents.delete(document);
        audit.record("DOCUMENT_REMOVED", describe("Removed", document), userId, applicationId);
    }

    @Transactional(readOnly = true)
    public Download downloadForUser(Long applicationId, Long documentId, Long userId) {
        return read(find(ownApplication(applicationId, userId).getId(), documentId));
    }

    /** Opening someone's papers is recorded, unlike a borrower opening their own. */
    public Download download(Long applicationId, Long documentId, Long adminId) {
        Document document = find(applicationId, documentId);
        audit.record("DOCUMENT_OPENED", describe("Opened", document), adminId, applicationId);
        return read(document);
    }

    public Document accept(Long applicationId, Long documentId, Long adminId) {
        Document document = findToCheck(applicationId, documentId);
        document.accept();
        audit.record("DOCUMENT_ACCEPTED", describe("Accepted", document), adminId, applicationId);
        return document;
    }

    public Document reject(Long applicationId, Long documentId, String reason, Long adminId) {
        Document document = findToCheck(applicationId, documentId);
        document.reject(reason.strip());
        audit.record("DOCUMENT_REJECTED", describe("Rejected", document), adminId, applicationId);
        notifications.documentRejected(document);
        return document;
    }

    private Download read(Document document) {
        return new Download(
                document.getFileName(), document.getContentType(), documents.findContent(document.getId()));
    }

    private Document findToCheck(Long applicationId, Long documentId) {
        Document document = find(applicationId, documentId);
        requireOpen(document.getApplication());
        return document;
    }

    private Document find(Long applicationId, Long documentId) {
        return documents.findByIdAndApplicationId(documentId, applicationId)
                .orElseThrow(() -> new NotFoundException("That document does not exist."));
    }

    private LoanApplication ownApplication(Long applicationId, Long userId) {
        return applications.findByIdAndUserId(applicationId, userId)
                .orElseThrow(() -> new NotFoundException("That application does not exist."));
    }

    private static void requireOpen(LoanApplication application) {
        if (!application.getStatus().isOpen()) {
            throw new ConflictException("This application is already " + application.getStatus().label() + ".");
        }
    }

    private static String describe(String action, Document document) {
        String type = document.getDocumentType().name().toLowerCase().replace('_', ' ').replace(" id", " ID");
        return "%s %s for %s".formatted(
                action, type.equals("other") ? "a document" : type, document.getApplication().getReference());
    }

    /** Some browsers send a full path. Control characters would break the download header. */
    private static String cleanName(String name) {
        String base = name == null ? "" : name.substring(Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\')) + 1);
        base = base.replaceAll("\\p{Cntrl}", "").strip();
        if (base.isEmpty()) {
            return "document";
        }
        return base.length() <= MAX_NAME_LENGTH ? base : base.substring(base.length() - MAX_NAME_LENGTH);
    }
}
