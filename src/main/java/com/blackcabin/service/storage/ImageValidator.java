package com.blackcabin.service.storage;

import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * Validates cabin images by declared MIME type, size, and magic bytes before any bytes are
 * persisted. The extension used on disk is derived from the detected signature, never from
 * the client-supplied filename.
 */
@Component
public class ImageValidator {

    public static final long MAX_BYTES = 5L * 1024 * 1024;

    public record ValidatedImage(byte[] bytes, String extension, String contentType) {
    }

    public ValidatedImage validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please choose an image to upload.");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("Images must be 5 MB or smaller.");
        }
        String declared = file.getContentType();
        if (declared == null || !(declared.equals("image/jpeg")
                || declared.equals("image/png")
                || declared.equals("image/webp"))) {
            throw new IllegalArgumentException("Only JPEG, PNG, or WebP images are allowed.");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new IllegalArgumentException("The image could not be read.", e);
        }
        String extension = detect(bytes);
        if (extension == null) {
            throw new IllegalArgumentException("The file is not a valid JPEG, PNG, or WebP image.");
        }
        String contentType = switch (extension) {
            case "jpg" -> "image/jpeg";
            case "png" -> "image/png";
            default -> "image/webp";
        };
        return new ValidatedImage(bytes, extension, contentType);
    }

    private static String detect(byte[] bytes) {
        if (bytes.length >= 3 && (bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8 && (bytes[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (bytes.length >= 8 && (bytes[0] & 0xFF) == 0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G'
                && (bytes[4] & 0xFF) == 0x0D && (bytes[5] & 0xFF) == 0x0A && (bytes[6] & 0xFF) == 0x1A && (bytes[7] & 0xFF) == 0x0A) {
            return "png";
        }
        if (bytes.length >= 12 && bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P') {
            return "webp";
        }
        return null;
    }
}
