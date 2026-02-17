package com.holmes.todoservice.dto.request;

import lombok.Data;

@Data
public class AttachmentUpdateRequest {
    private String filename;
    private String url;
    private String mimeType;
    private Long sizeBytes;
}
