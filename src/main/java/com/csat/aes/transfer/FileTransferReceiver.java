package com.csat.aes.transfer;

import com.csat.aes.crypto.AesFileCryptor;
import com.csat.aes.crypto.AuthenticationException;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FileTransferReceiver {
    private final AesFileCryptor cryptor;

    public FileTransferReceiver() {
        this.cryptor = new AesFileCryptor();
    }

    public ReceiveResult receiveAndDecryptOnce(int port, Path outputDirectory, char[] password)
            throws IOException, AuthenticationException {
        validatePort(port);
        Files.createDirectories(outputDirectory);

        Path encryptedTemp = Files.createTempFile(outputDirectory, "incoming-", ".enc");
        Path decryptedOutput = null;

        try (ServerSocket serverSocket = new ServerSocket(port);
             Socket socket = serverSocket.accept();
             DataInputStream in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
             OutputStream encryptedOut = Files.newOutputStream(encryptedTemp)) {

            int magic = in.readInt();
            if (magic != TransferProtocol.MAGIC) {
                throw new IOException("Protocol khong hop le.");
            }

            String incomingName = sanitizeFileName(in.readUTF());
            long fileSize = in.readLong();
            if (fileSize < 0) {
                throw new IOException("Kich thuoc file khong hop le.");
            }

            copyExactly(in, encryptedOut, fileSize);

            decryptedOutput = resolveAvailableFile(outputDirectory, incomingName);
            cryptor.decryptFile(encryptedTemp, decryptedOutput, password);

            String plaintextPreview = PreviewTextBuilder.plaintextPreview(decryptedOutput);
            String encryptedPreview = PreviewTextBuilder.encryptedPreviewBase64(encryptedTemp);

            String senderAddress = socket.getInetAddress() != null
                    ? socket.getInetAddress().getHostAddress()
                    : "unknown";

            return new ReceiveResult(decryptedOutput, senderAddress, plaintextPreview, encryptedPreview);
        } finally {
            Files.deleteIfExists(encryptedTemp);
            if (decryptedOutput != null && !Files.exists(decryptedOutput)) {
                Files.deleteIfExists(decryptedOutput);
            }
        }
    }

    private void copyExactly(DataInputStream in, OutputStream out, long size) throws IOException {
        byte[] buffer = new byte[TransferProtocol.BUFFER_SIZE];
        long remaining = size;
        while (remaining > 0) {
            int wanted = (int) Math.min(buffer.length, remaining);
            int read = in.read(buffer, 0, wanted);
            if (read == -1) {
                throw new EOFException("Ket noi bi ngat khi dang nhan file.");
            }
            out.write(buffer, 0, read);
            remaining -= read;
        }
    }

    private Path resolveAvailableFile(Path directory, String filename) {
        String baseName = filename;
        String extension = "";

        int dot = filename.lastIndexOf('.');
        if (dot > 0 && dot < filename.length() - 1) {
            baseName = filename.substring(0, dot);
            extension = filename.substring(dot);
        }

        Path candidate = directory.resolve(filename);
        if (!Files.exists(candidate)) {
            return candidate;
        }

        int counter = 1;
        while (true) {
            candidate = directory.resolve(baseName + "_" + counter + extension);
            if (!Files.exists(candidate)) {
                return candidate;
            }
            counter++;
        }
    }

    private String sanitizeFileName(String incomingName) {
        if (incomingName == null || incomingName.isBlank()) {
            return "received_file.bin";
        }

        String fileNameOnly = Path.of(incomingName).getFileName().toString().trim();
        String sanitized = fileNameOnly.replaceAll("[\\\\/:*?\"<>|]", "_");
        return sanitized.isBlank() ? "received_file.bin" : sanitized;
    }

    private void validatePort(int port) {
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Port phai nam trong khoang 1..65535");
        }
    }
}