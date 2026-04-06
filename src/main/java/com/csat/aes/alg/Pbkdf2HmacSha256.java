package com.csat.aes.alg;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class Pbkdf2HmacSha256 {
    private static final int HASH_LENGTH = 32;

    public byte[] deriveKey(char[] password, byte[] salt, int iterations, int keyLength) {
        if (iterations <= 0) {
            throw new IllegalArgumentException("So vong PBKDF2 phai > 0");
        }
        if (keyLength <= 0) {
            throw new IllegalArgumentException("Do dai key phai > 0");
        }

        byte[] passwordBytes = new String(password).getBytes(StandardCharsets.UTF_8);
        int blockCount = (int) Math.ceil(keyLength / (double) HASH_LENGTH);
        byte[] derived = new byte[keyLength];

        try {
            int outOffset = 0;
            for (int blockIndex = 1; blockIndex <= blockCount; blockIndex++) {
                byte[] t = computeBlock(passwordBytes, salt, iterations, blockIndex);
                int toCopy = Math.min(HASH_LENGTH, keyLength - outOffset);
                System.arraycopy(t, 0, derived, outOffset, toCopy);
                outOffset += toCopy;
                Arrays.fill(t, (byte) 0);
            }
            return derived;
        } finally {
            Arrays.fill(passwordBytes, (byte) 0);
        }
    }

    private byte[] computeBlock(byte[] passwordBytes, byte[] salt, int iterations, int blockIndex) {
        byte[] blockIndexBytes = new byte[]{
                (byte) (blockIndex >>> 24),
                (byte) (blockIndex >>> 16),
                (byte) (blockIndex >>> 8),
                (byte) blockIndex
        };

        byte[] initial = new byte[salt.length + 4];
        System.arraycopy(salt, 0, initial, 0, salt.length);
        System.arraycopy(blockIndexBytes, 0, initial, salt.length, 4);

        byte[] u = HmacSha256.compute(passwordBytes, initial);
        byte[] t = Arrays.copyOf(u, u.length);
        Arrays.fill(initial, (byte) 0);

        for (int i = 1; i < iterations; i++) {
            byte[] next = HmacSha256.compute(passwordBytes, u);
            for (int j = 0; j < t.length; j++) {
                t[j] ^= next[j];
            }
            Arrays.fill(u, (byte) 0);
            u = next;
        }

        Arrays.fill(u, (byte) 0);
        return t;
    }
}