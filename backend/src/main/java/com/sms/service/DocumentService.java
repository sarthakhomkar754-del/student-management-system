package com.sms.service;

import com.sms.dto.DocumentDto;
import com.sms.entity.Document;
import com.sms.entity.User;
import com.sms.repository.DocumentRepository;
import com.sms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public List<DocumentDto> getAllDocuments() {
        return documentRepository.findAll().stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public DocumentDto createDocument(DocumentDto dto, String username) {
        User uploader = userRepository.findByUsernameOrEmail(username)
                .orElse(null);

        Document.DocumentType docType = Document.DocumentType.OTHER;
        if (dto.getCategory() != null) {
            try {
                docType = Document.DocumentType.valueOf(dto.getCategory().toUpperCase());
            } catch (Exception ignored) {
            }
        }

        Document document = Document.builder()
                .title(dto.getTitle())
                .documentType(docType)
                .filePath(dto.getFilePath())
                .fileSize(dto.getFileSize() != null ? dto.getFileSize() : 1024L * 1024L)
                .fileType(dto.getFileType() != null ? dto.getFileType() : "application/pdf")
                .accessRole(Document.AccessRole.ALL)
                .uploadedBy(uploader)
                .build();

        Document saved = documentRepository.save(document);

        if (uploader != null) {
            auditLogService.logAction(
                    uploader.getId(),
                    uploader.getUsername(),
                    "DOCUMENT_UPLOADED",
                    "DOCUMENT",
                    saved.getId().toString(),
                    "Uploaded institutional document: " + saved.getTitle(),
                    null
            );
        }

        return mapToDto(saved);
    }

    private DocumentDto mapToDto(Document d) {
        String uploaderName = d.getUploadedBy() != null
                ? d.getUploadedBy().getFirstName() + " " + d.getUploadedBy().getLastName()
                : "Institution";

        return DocumentDto.builder()
                .id(d.getId())
                .title(d.getTitle())
                .category(d.getDocumentType().name())
                .documentType(d.getDocumentType().name())
                .filePath(d.getFilePath())
                .fileSize(d.getFileSize())
                .fileType(d.getFileType())
                .accessRole(d.getAccessRole().name())
                .uploadedByName(uploaderName)
                .createdAt(d.getCreatedAt())
                .build();
    }
}
