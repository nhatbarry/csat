package com.csat.aes.alg;

import java.util.Arrays;

public final class AesCtrTransformer {
    private static final int BLOCK_SIZE = 16;

    private final AesBlockCipher cipher;
    private final byte[] counter;
    private final byte[] keystreamBlock;
    private int keystreamIndex;

    public AesCtrTransformer(byte[] aesKey, byte[] initialCounter) {
        if (initialCounter.length != BLOCK_SIZE) {
            throw new IllegalArgumentException("Counter CTR phai co do dai 16 byte");
        }

        this.cipher = new AesBlockCipher(aesKey);
        this.counter = Arrays.copyOf(initialCounter, initialCounter.length);
        this.keystreamBlock = new byte[BLOCK_SIZE];
        this.keystreamIndex = BLOCK_SIZE;
    }

    public void transformInPlace(byte[] data, int offset, int length) {
        for (int i = 0; i < length; i++) {
            if (keystreamIndex == BLOCK_SIZE) {
                cipher.encryptBlock(counter, 0, keystreamBlock, 0);
                incrementCounter();
                keystreamIndex = 0;
            }
            data[offset + i] ^= keystreamBlock[keystreamIndex++];
        }
    }

    private void incrementCounter() {
        for (int i = counter.length - 1; i >= 0; i--) {
            counter[i]++;
            if (counter[i] != 0) {
                break;
            }
        }
    }
}