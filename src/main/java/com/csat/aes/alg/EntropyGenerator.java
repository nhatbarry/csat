package com.csat.aes.alg;

public final class EntropyGenerator {
    private long state0;
    private long state1;

    public EntropyGenerator() {
        long seedA = System.nanoTime() ^ 0x9E3779B97F4A7C15L;
        long seedB = System.currentTimeMillis() ^ 0xBF58476D1CE4E5B9L;
        if (seedA == 0 && seedB == 0) {
            seedB = 0x94D049BB133111EBL;
        }
        this.state0 = mix(seedA);
        this.state1 = mix(seedB);
    }

    public byte[] nextBytes(int length) {
        byte[] out = new byte[length];
        int index = 0;
        while (index < length) {
            long value = nextLong();
            for (int i = 0; i < 8 && index < length; i++) {
                out[index++] = (byte) (value >>> (i * 8));
            }
        }
        return out;
    }

    private long nextLong() {
        long s1 = state0;
        long s0 = state1;
        state0 = s0;
        s1 ^= s1 << 23;
        state1 = s1 ^ s0 ^ (s1 >>> 17) ^ (s0 >>> 26);
        return state1 + s0;
    }

    private long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}