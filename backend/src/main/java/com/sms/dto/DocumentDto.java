package com.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentDto {
    private Long id;
    private String title;
    private String category;
    private String documentType;
    private String filePath;
    private Long fileSize;
    private String fileType;
    private String accessRole;
    private String uploadedByName;
    private LocalDateTime createdAt;
}
