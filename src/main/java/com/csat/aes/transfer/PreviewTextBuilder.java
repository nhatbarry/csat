package com.csat.aes.transfer;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

public final class PreviewTextBuilder {
    private static final int DEFAULT_TEXT_PREVIEW_BYTES = 200;
    private static final int DEFAULT_BINARY_PREVIEW_BYTES = 64;

    private PreviewTextBuilder() {
    }

    public static String plaintextPreview(Path file) throws IOException {
        byte[] previewBytes;
        try (InputStream in = Files.newInputStream(file)) {
            previewBytes = in.readNBytes(DEFAULT_TEXT_PREVIEW_BYTES);
        }

        String text = new String(previewBytes, StandardCharsets.UTF_8)
                .replace("\r", " ")
                .replace("\n", " ")
                .replace("\t", " ");

        if (text.length() > 140) {
            text = text.substring(0, 140) + "...";
        }

        if (text.isBlank()) {
            return "(khong co noi dung van ban de hien thi)";
        }

        return text;
    }

    public static String encryptedPreviewBase64(Path encryptedFile) throws IOException {
        byte[] previewBytes;
        try (InputStream in = Files.newInputStream(encryptedFile)) {
            previewBytes = in.readNBytes(DEFAULT_BINARY_PREVIEW_BYTES);
        }

        String base64 = Base64.getEncoder().encodeToString(previewBytes);
        if (base64.length() > 120) {
            return base64.substring(0, 120) + "...";
        }
        return base64;
    }
}