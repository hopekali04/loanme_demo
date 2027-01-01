package com.fintech.loanportal.controller;

import com.fintech.loanportal.service.DocumentService.Download;
import java.nio.charset.StandardCharsets;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/** Always an attachment, so an uploaded file never runs as a page on this site. */
final class FileResponse {

    private FileResponse() {
    }

    static ResponseEntity<byte[]> of(Download file) {
        String disposition = ContentDisposition.attachment()
                .filename(file.fileName(), StandardCharsets.UTF_8)
                .build()
                .toString();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                .body(file.content());
    }
}
