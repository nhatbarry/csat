package com.csat.aes.transfer;

import java.nio.file.Path;

public record ReceiveResult(Path outputFile, String senderAddress, String plaintextPreview, String encryptedPreview) {
}