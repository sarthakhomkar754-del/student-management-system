package com.sms.controller;

import com.sms.dto.ApiResponse;
import com.sms.dto.DocumentDto;
import com.sms.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<DocumentDto>>> getAllDocuments() {
        return ResponseEntity.ok(ApiResponse.success(documentService.getAllDocuments()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<DocumentDto>> createDocument(
            @RequestBody DocumentDto dto,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        DocumentDto created = documentService.createDocument(dto, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Document published successfully", created));
    }
}
