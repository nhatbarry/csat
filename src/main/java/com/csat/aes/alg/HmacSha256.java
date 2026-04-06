package com.csat.aes.alg;

import java.util.Arrays;

public final class HmacSha256 {
    private static final int BLOCK_SIZE = 64;

    private final byte[] ipad;
    private final byte[] opad;
    private final Sha256Digest innerDigest;

    public HmacSha256(byte[] key) {
        byte[] normalizedKey = normalizeKey(key);

        this.ipad = new byte[BLOCK_SIZE];
        this.opad = new byte[BLOCK_SIZE];
        for (int i = 0; i < BLOCK_SIZE; i++) {
            ipad[i] = (byte) (normalizedKey[i] ^ 0x36);
            opad[i] = (byte) (normalizedKey[i] ^ 0x5C);
        }

        this.innerDigest = new Sha256Digest();
        this.innerDigest.update(ipad);

        Arrays.fill(normalizedKey, (byte) 0);
    }

    public void update(byte[] data) {
        innerDigest.update(data);
    }

    public void update(byte[] data, int offset, int length) {
        innerDigest.update(data, offset, length);
    }

    public byte[] doFinal() {
        byte[] innerHash = innerDigest.digest();

        Sha256Digest outer = new Sha256Digest();
        outer.update(opad);
        outer.update(innerHash);
        byte[] mac = outer.digest();

        Arrays.fill(innerHash, (byte) 0);
        Arrays.fill(ipad, (byte) 0);
        Arrays.fill(opad, (byte) 0);

        return mac;
    }

    public static byte[] compute(byte[] key, byte[] message) {
        HmacSha256 hmac = new HmacSha256(key);
        hmac.update(message);
        return hmac.doFinal();
    }

    private byte[] normalizeKey(byte[] key) {
        byte[] normalized;
        if (key.length > BLOCK_SIZE) {
            normalized = Sha256Digest.hash(key);
        } else {
            normalized = Arrays.copyOf(key, key.length);
        }

        if (normalized.length < BLOCK_SIZE) {
            normalized = Arrays.copyOf(normalized, BLOCK_SIZE);
        }
        return normalized;
    }
}