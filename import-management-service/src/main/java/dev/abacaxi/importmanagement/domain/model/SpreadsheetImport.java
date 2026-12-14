package dev.abacaxi.importmanagement.domain.model;

import java.time.Instant;

/**
 * Stores the metadata required to identify and retrieve an uploaded spreadsheet.
 *
 * The original file is stored outside the domain model. This object retains
 * its storage reference and integrity metadata.
 *
 * @param originalFilename original uploaded filename
 * @param contentType detected or declared content type
 * @param sizeBytes original file size in bytes
 * @param sha256 SHA-256 checksum of the original file
 * @param storageKey reference used to retrieve the stored file
 * @param uploadedAt timestamp when the file was uploaded
 */
public record SpreadsheetImport(
        String originalFilename,
        String contentType,
        long sizeBytes,
        String sha256,
        String storageKey,
        Instant uploadedAt
) {
    public SpreadsheetImport {
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new IllegalArgumentException("Original filename is required");
        }

        if (contentType == null || contentType.isBlank()) {
            throw new IllegalArgumentException("Content type is required");
        }

        if (sizeBytes <= 0) {
            throw new IllegalArgumentException("File size must be greater than zero");
        }

        if (sha256 == null || sha256.isBlank()) {
            throw new IllegalArgumentException("SHA-256 checksum is required");
        }

        if (storageKey == null || storageKey.isBlank()) {
            throw new IllegalArgumentException("Storage key is required");
        }

        if (uploadedAt == null) {
            throw new IllegalArgumentException("Upload timestamp is required");
        }
    }
}
