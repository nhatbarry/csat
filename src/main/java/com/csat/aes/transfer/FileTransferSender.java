package com.csat.aes.transfer;

import com.csat.aes.crypto.AesFileCryptor;
import com.csat.aes.config.CryptoParameters;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FileTransferSender {
    private final AesFileCryptor cryptor;

    public FileTransferSender() {
        this.cryptor = new AesFileCryptor();
    }

    public SendResult sendEncryptedFile(Path inputFile, String host, int port, char[] password)
            throws IOException {
        return sendEncryptedFile(inputFile, host, port, password, CryptoParameters.DEFAULT_AES_KEY_BITS);
    }

    public SendResult sendEncryptedFile(Path inputFile, String host, int port, char[] password, int aesKeyBits)
            throws IOException {
        validateHost(host);
        validatePort(port);

        Path encryptedTemp = Files.createTempFile("aes-send-", ".enc");
        try {
            cryptor.encryptFile(inputFile, encryptedTemp, password, aesKeyBits);
            String encryptedPreview = PreviewTextBuilder.encryptedPreviewBase64(encryptedTemp);
            sendFileOverSocket(encryptedTemp, inputFile.getFileName().toString(), host, port);
            return new SendResult(encryptedPreview);
        } finally {
            Files.deleteIfExists(encryptedTemp);
        }
    }

    private void sendFileOverSocket(Path encryptedFile, String originalFileName, String host, int port)
            throws IOException {
        long size = Files.size(encryptedFile);

        try (Socket socket = new Socket(host, port);
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
             InputStream fileIn = Files.newInputStream(encryptedFile)) {

            out.writeInt(TransferProtocol.MAGIC);
            out.writeUTF(originalFileName);
            out.writeLong(size);

            byte[] buffer = new byte[TransferProtocol.BUFFER_SIZE];
            int read;
            while ((read = fileIn.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
        }
    }

    private void validateHost(String host) {
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("Host khong duoc de trong.");
        }
    }

    private void validatePort(int port) {
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Port phai nam trong khoang 1..65535");
        }
    }
}