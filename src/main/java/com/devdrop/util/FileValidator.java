package com.devdrop.util;

import org.springframework.web.multipart.MultipartFile;

public final class FileValidator {

    private static final long MAX_SIZE_BYTES = 15L * 1024 * 1024;
    private static final String PDF_CONTENT_TYPE = "application/pdf";

    private FileValidator() {
    }

    public static void validatePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new IllegalArgumentException("File size must not exceed 15MB");
        }
        String contentType = file.getContentType();
        String filename = file.getOriginalFilename();
        boolean pdfContentType = PDF_CONTENT_TYPE.equalsIgnoreCase(contentType);
        boolean pdfExtension = filename != null && filename.toLowerCase().endsWith(".pdf");
        if (!pdfContentType && !pdfExtension) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }
    }
}
