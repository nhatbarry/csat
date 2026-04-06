package com.csat.aes.io;

import com.csat.aes.config.CryptoParameters;
import com.csat.aes.model.EncryptedFileHeader;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public final class EncryptedFileHeaderCodec {
    public byte[] encode(EncryptedFileHeader header) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(baos)) {
            out.writeInt(CryptoParameters.MAGIC);
            out.writeInt(header.version());
            out.writeInt(header.iterations());
            out.writeLong(header.ciphertextLength());
            out.writeInt(header.aesKeyBits());

            out.writeInt(header.salt().length);
            out.write(header.salt());

            out.writeInt(header.iv().length);
            out.write(header.iv());

            out.writeInt(header.macLength());
            out.flush();
            return baos.toByteArray();
        }
    }

    public void write(DataOutputStream out, EncryptedFileHeader header) throws IOException {
        out.write(encode(header));
    }

    public EncryptedFileHeader read(DataInputStream in) throws IOException {
        int magic = in.readInt();
        if (magic != CryptoParameters.MAGIC) {
            throw new IOException("Dinh dang file khong hop le");
        }

        int version = in.readInt();
        if (version != CryptoParameters.FORMAT_VERSION) {
            throw new IOException("Version file khong duoc ho tro");
        }

        int iterations = in.readInt();
        if (iterations <= 0) {
            throw new IOException("So vong lap key khong hop le");
        }

        long ciphertextLength = in.readLong();
        if (ciphertextLength < 0) {
            throw new IOException("Do dai du lieu ma hoa khong hop le");
        }

        int aesKeyBits = in.readInt();
        if (!CryptoParameters.isSupportedAesKeyBits(aesKeyBits)) {
            throw new IOException("Do dai khoa AES khong hop le");
        }

        int saltLength = in.readInt();
        if (saltLength <= 0 || saltLength > 64) {
            throw new IOException("Salt khong hop le");
        }
        byte[] salt = in.readNBytes(saltLength);
        if (salt.length != saltLength) {
            throw new IOException("File bi thieu du lieu (salt)");
        }

        int ivLength = in.readInt();
        if (ivLength <= 0 || ivLength > 32) {
            throw new IOException("IV khong hop le");
        }
        byte[] iv = in.readNBytes(ivLength);
        if (iv.length != ivLength) {
            throw new IOException("File bi thieu du lieu (iv)");
        }

        int macLength = in.readInt();
        if (macLength <= 0 || macLength > 64) {
            throw new IOException("MAC length khong hop le");
        }

        return new EncryptedFileHeader(version, iterations, ciphertextLength, aesKeyBits, salt, iv, macLength);
    }
}