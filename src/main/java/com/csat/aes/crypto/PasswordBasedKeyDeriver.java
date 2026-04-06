package com.csat.aes.crypto;

import com.csat.aes.alg.Pbkdf2HmacSha256;

import java.util.Arrays;

public final class PasswordBasedKeyDeriver {
    private final Pbkdf2HmacSha256 pbkdf2;

    public PasswordBasedKeyDeriver() {
        this.pbkdf2 = new Pbkdf2HmacSha256();
    }

    public byte[] deriveKeyMaterial(char[] password, byte[] salt, int iterations, int derivedLength) {
        byte[] keyMaterial = pbkdf2.deriveKey(password, salt, iterations, derivedLength);
        if (keyMaterial.length != derivedLength) {
            Arrays.fill(keyMaterial, (byte) 0);
            throw new IllegalStateException("Khong tao du key material theo cau hinh");
        }
        return keyMaterial;
    }
}