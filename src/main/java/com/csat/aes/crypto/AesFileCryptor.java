package com.csat.aes.crypto;

import com.csat.aes.alg.AesCtrTransformer;
import com.csat.aes.alg.ConstantTime;
import com.csat.aes.alg.EntropyGenerator;
import com.csat.aes.alg.HmacSha256;
import com.csat.aes.config.CryptoParameters;
import com.csat.aes.io.EncryptedFileHeaderCodec;
import com.csat.aes.model.EncryptedFileHeader;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public final class AesFileCryptor {
    private final PasswordBasedKeyDeriver keyDeriver;
    private final EncryptedFileHeaderCodec headerCodec;
    private final EntropyGenerator entropyGenerator;

    public AesFileCryptor() {
        this.keyDeriver = new PasswordBasedKeyDeriver();
        this.headerCodec = new EncryptedFileHeaderCodec();
        this.entropyGenerator = new EntropyGenerator();
    }

    public void encryptFile(Path inputFile, Path outputFile, char[] password) throws IOException {
        encryptFile(inputFile, outputFile, password, CryptoParameters.DEFAULT_AES_KEY_BITS);
    }

    public void encryptFile(Path inputFile, Path outputFile, char[] password, int aesKeyBits) throws IOException {
        int aesKeyLength = CryptoParameters.aesKeyBytes(aesKeyBits);

        validateInputFile(inputFile);
        createOutputDirectory(outputFile);

        byte[] salt = entropyGenerator.nextBytes(CryptoParameters.SALT_LENGTH);
        byte[] iv = entropyGenerator.nextBytes(CryptoParameters.IV_LENGTH);
        int derivedLength = aesKeyLength + CryptoParameters.MAC_KEY_LENGTH;
        byte[] keyMaterial = keyDeriver.deriveKeyMaterial(password, salt, CryptoParameters.PBKDF2_ITERATIONS, derivedLength);
        byte[] aesKey = Arrays.copyOfRange(keyMaterial, 0, aesKeyLength);
        byte[] macKey = Arrays.copyOfRange(keyMaterial, aesKeyLength, keyMaterial.length);

        long plaintextLength = Files.size(inputFile);
        EncryptedFileHeader header = new EncryptedFileHeader(
                CryptoParameters.FORMAT_VERSION,
                CryptoParameters.PBKDF2_ITERATIONS,
                plaintextLength,
                aesKeyBits,
                salt,
                iv,
                CryptoParameters.MAC_LENGTH
        );

        try (InputStream in = Files.newInputStream(inputFile);
             OutputStream out = Files.newOutputStream(outputFile);
             DataOutputStream dataOut = new DataOutputStream(out)) {

            byte[] headerBytes = headerCodec.encode(header);
            dataOut.write(headerBytes);

            HmacSha256 hmac = new HmacSha256(macKey);
            hmac.update(headerBytes);

            AesCtrTransformer ctr = new AesCtrTransformer(aesKey, iv);
            encryptStream(in, dataOut, ctr, hmac);

            byte[] mac = hmac.doFinal();
            dataOut.write(mac);
            dataOut.flush();

            Arrays.fill(mac, (byte) 0);
            Arrays.fill(headerBytes, (byte) 0);
        } finally {
            wipeSecrets(keyMaterial, aesKey, macKey, salt, iv);
        }
    }

    public void decryptFile(Path inputFile, Path outputFile, char[] password)
            throws IOException, AuthenticationException {
        validateInputFile(inputFile);
        createOutputDirectory(outputFile);

        byte[] keyMaterial = null;
        byte[] aesKey = null;
        byte[] macKey = null;
        Path tempOutput = Files.createTempFile(outputFile.toAbsolutePath().getParent(), "dec-", ".tmp");

        try (InputStream in = Files.newInputStream(inputFile);
             DataInputStream dataIn = new DataInputStream(in);
             OutputStream plainOut = Files.newOutputStream(tempOutput)) {

            EncryptedFileHeader header = headerCodec.read(dataIn);
            byte[] headerBytes = headerCodec.encode(header);

            int aesKeyLength = CryptoParameters.aesKeyBytes(header.aesKeyBits());
            int derivedLength = aesKeyLength + CryptoParameters.MAC_KEY_LENGTH;

            keyMaterial = keyDeriver.deriveKeyMaterial(password, header.salt(), header.iterations(), derivedLength);
            aesKey = Arrays.copyOfRange(keyMaterial, 0, aesKeyLength);
            macKey = Arrays.copyOfRange(keyMaterial, aesKeyLength, keyMaterial.length);

            HmacSha256 hmac = new HmacSha256(macKey);
            hmac.update(headerBytes);

            AesCtrTransformer ctr = new AesCtrTransformer(aesKey, header.iv());
            decryptStream(dataIn, plainOut, ctr, hmac, header.ciphertextLength());

            byte[] expectedMac = null;
            byte[] actualMac = null;
            try {
                expectedMac = readExactly(dataIn, header.macLength(), "MAC");
                actualMac = hmac.doFinal();

                if (!ConstantTime.equals(expectedMac, actualMac)) {
                    throw new AuthenticationException("Sai mat khau hoac file da bi thay doi.");
                }

                plainOut.flush();
                Files.move(tempOutput, outputFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } finally {
                if (expectedMac != null) {
                    Arrays.fill(expectedMac, (byte) 0);
                }
                if (actualMac != null) {
                    Arrays.fill(actualMac, (byte) 0);
                }
                Arrays.fill(headerBytes, (byte) 0);
            }
        } finally {
            Files.deleteIfExists(tempOutput);
            wipeSecrets(keyMaterial, aesKey, macKey);
        }
    }

    private void encryptStream(InputStream in,
                               OutputStream out,
                               AesCtrTransformer ctr,
                               HmacSha256 hmac) throws IOException {
        byte[] buffer = new byte[CryptoParameters.BUFFER_SIZE];
        int read;
        while ((read = in.read(buffer)) != -1) {
            ctr.transformInPlace(buffer, 0, read);
            out.write(buffer, 0, read);
            hmac.update(buffer, 0, read);
        }
    }

    private void decryptStream(InputStream in,
                               OutputStream out,
                               AesCtrTransformer ctr,
                               HmacSha256 hmac,
                               long ciphertextLength) throws IOException {
        byte[] buffer = new byte[CryptoParameters.BUFFER_SIZE];
        long remaining = ciphertextLength;

        while (remaining > 0) {
            int wanted = (int) Math.min(buffer.length, remaining);
            int read = in.read(buffer, 0, wanted);
            if (read == -1) {
                throw new EOFException("File bi thieu du lieu ciphertext.");
            }

            hmac.update(buffer, 0, read);
            ctr.transformInPlace(buffer, 0, read);
            out.write(buffer, 0, read);
            remaining -= read;
        }
    }

    private byte[] readExactly(InputStream in, int length, String label) throws IOException {
        byte[] data = in.readNBytes(length);
        if (data.length != length) {
            throw new EOFException("File bi thieu du lieu (" + label + ")");
        }
        return data;
    }

    private void validateInputFile(Path inputFile) throws IOException {
        if (!Files.exists(inputFile) || !Files.isRegularFile(inputFile)) {
            throw new IOException("Khong tim thay file dau vao: " + inputFile);
        }
    }

    private void createOutputDirectory(Path outputFile) throws IOException {
        Path parent = outputFile.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
    }

    private void wipeSecrets(byte[]... arrays) {
        for (byte[] array : arrays) {
            if (array != null) {
                Arrays.fill(array, (byte) 0);
            }
        }
    }
}