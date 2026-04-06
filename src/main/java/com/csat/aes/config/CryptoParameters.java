package com.csat.aes.config;

public final class CryptoParameters {
    public static final int MAGIC = 0x41455331;
    public static final int FORMAT_VERSION = 3;

    public static final int SALT_LENGTH = 16;
    public static final int IV_LENGTH = 16;

    public static final int AES_KEY_BITS_128 = 128;
    public static final int AES_KEY_BITS_192 = 192;
    public static final int AES_KEY_BITS_256 = 256;
    public static final int DEFAULT_AES_KEY_BITS = AES_KEY_BITS_256;

    public static final int MAC_KEY_LENGTH = 32;
    public static final int MAC_LENGTH = 32;
    public static final int PBKDF2_ITERATIONS = 120_000;
    public static final int BUFFER_SIZE = 8 * 1024;

    private CryptoParameters() {
    }

    public static boolean isSupportedAesKeyBits(int aesKeyBits) {
        return aesKeyBits == AES_KEY_BITS_128
                || aesKeyBits == AES_KEY_BITS_192
                || aesKeyBits == AES_KEY_BITS_256;
    }

    public static int aesKeyBytes(int aesKeyBits) {
        if (!isSupportedAesKeyBits(aesKeyBits)) {
            throw new IllegalArgumentException("Do dai khoa AES phai la 128, 192 hoac 256 bit");
        }
        return aesKeyBits / 8;
    }
}