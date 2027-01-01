package com.fintech.loanportal.repository;

import com.fintech.loanportal.entity.Document;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByApplicationIdOrderByUploadedAt(Long applicationId);

    Optional<Document> findByIdAndApplicationId(Long id, Long applicationId);

    long countByApplicationId(Long applicationId);

    @Modifying
    @Query(value = "INSERT INTO document_files (document_id, content) VALUES (:id, :content)", nativeQuery = true)
    void saveContent(Long id, byte[] content);

    @Query(value = "SELECT content FROM document_files WHERE document_id = :id", nativeQuery = true)
    byte[] findContent(Long id);
}
