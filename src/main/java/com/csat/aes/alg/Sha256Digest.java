package com.csat.aes.alg;

public final class Sha256Digest {
    private static final int[] K = {
            0x428A2F98, 0x71374491, 0xB5C0FBCF, 0xE9B5DBA5,
            0x3956C25B, 0x59F111F1, 0x923F82A4, 0xAB1C5ED5,
            0xD807AA98, 0x12835B01, 0x243185BE, 0x550C7DC3,
            0x72BE5D74, 0x80DEB1FE, 0x9BDC06A7, 0xC19BF174,
            0xE49B69C1, 0xEFBE4786, 0x0FC19DC6, 0x240CA1CC,
            0x2DE92C6F, 0x4A7484AA, 0x5CB0A9DC, 0x76F988DA,
            0x983E5152, 0xA831C66D, 0xB00327C8, 0xBF597FC7,
            0xC6E00BF3, 0xD5A79147, 0x06CA6351, 0x14292967,
            0x27B70A85, 0x2E1B2138, 0x4D2C6DFC, 0x53380D13,
            0x650A7354, 0x766A0ABB, 0x81C2C92E, 0x92722C85,
            0xA2BFE8A1, 0xA81A664B, 0xC24B8B70, 0xC76C51A3,
            0xD192E819, 0xD6990624, 0xF40E3585, 0x106AA070,
            0x19A4C116, 0x1E376C08, 0x2748774C, 0x34B0BCB5,
            0x391C0CB3, 0x4ED8AA4A, 0x5B9CCA4F, 0x682E6FF3,
            0x748F82EE, 0x78A5636F, 0x84C87814, 0x8CC70208,
            0x90BEFFFA, 0xA4506CEB, 0xBEF9A3F7, 0xC67178F2
    };

    private final int[] state;
    private final byte[] buffer;
    private final int[] w;
    private long totalBytes;
    private int bufferLength;

    public Sha256Digest() {
        this.state = new int[]{
                0x6A09E667, 0xBB67AE85, 0x3C6EF372, 0xA54FF53A,
                0x510E527F, 0x9B05688C, 0x1F83D9AB, 0x5BE0CD19
        };
        this.buffer = new byte[64];
        this.w = new int[64];
        this.totalBytes = 0L;
        this.bufferLength = 0;
    }

    public void update(byte[] data) {
        update(data, 0, data.length);
    }

    public void update(byte[] data, int offset, int length) {
        if (length <= 0) {
            return;
        }

        int off = offset;
        int len = length;
        totalBytes += len;

        while (len > 0) {
            int copyLength = Math.min(len, 64 - bufferLength);
            System.arraycopy(data, off, buffer, bufferLength, copyLength);
            bufferLength += copyLength;
            off += copyLength;
            len -= copyLength;

            if (bufferLength == 64) {
                compress(buffer, 0);
                bufferLength = 0;
            }
        }
    }

    public byte[] digest() {
        long bitLength = totalBytes * 8L;

        buffer[bufferLength++] = (byte) 0x80;
        if (bufferLength > 56) {
            while (bufferLength < 64) {
                buffer[bufferLength++] = 0;
            }
            compress(buffer, 0);
            bufferLength = 0;
        }

        while (bufferLength < 56) {
            buffer[bufferLength++] = 0;
        }

        for (int i = 7; i >= 0; i--) {
            buffer[bufferLength++] = (byte) (bitLength >>> (8 * i));
        }
        compress(buffer, 0);
        bufferLength = 0;

        byte[] out = new byte[32];
        for (int i = 0; i < state.length; i++) {
            int value = state[i];
            int pos = i * 4;
            out[pos] = (byte) (value >>> 24);
            out[pos + 1] = (byte) (value >>> 16);
            out[pos + 2] = (byte) (value >>> 8);
            out[pos + 3] = (byte) value;
        }
        return out;
    }

    public static byte[] hash(byte[] input) {
        Sha256Digest digest = new Sha256Digest();
        digest.update(input);
        return digest.digest();
    }

    private void compress(byte[] block, int offset) {
        for (int i = 0; i < 16; i++) {
            int pos = offset + (i * 4);
            w[i] = ((block[pos] & 0xFF) << 24)
                    | ((block[pos + 1] & 0xFF) << 16)
                    | ((block[pos + 2] & 0xFF) << 8)
                    | (block[pos + 3] & 0xFF);
        }

        for (int i = 16; i < 64; i++) {
            int s0 = smallSigma0(w[i - 15]);
            int s1 = smallSigma1(w[i - 2]);
            w[i] = w[i - 16] + s0 + w[i - 7] + s1;
        }

        int a = state[0];
        int b = state[1];
        int c = state[2];
        int d = state[3];
        int e = state[4];
        int f = state[5];
        int g = state[6];
        int h = state[7];

        for (int i = 0; i < 64; i++) {
            int t1 = h + bigSigma1(e) + ch(e, f, g) + K[i] + w[i];
            int t2 = bigSigma0(a) + maj(a, b, c);
            h = g;
            g = f;
            f = e;
            e = d + t1;
            d = c;
            c = b;
            b = a;
            a = t1 + t2;
        }

        state[0] += a;
        state[1] += b;
        state[2] += c;
        state[3] += d;
        state[4] += e;
        state[5] += f;
        state[6] += g;
        state[7] += h;
    }

    private int ch(int x, int y, int z) {
        return (x & y) ^ (~x & z);
    }

    private int maj(int x, int y, int z) {
        return (x & y) ^ (x & z) ^ (y & z);
    }

    private int bigSigma0(int x) {
        return rotateRight(x, 2) ^ rotateRight(x, 13) ^ rotateRight(x, 22);
    }

    private int bigSigma1(int x) {
        return rotateRight(x, 6) ^ rotateRight(x, 11) ^ rotateRight(x, 25);
    }

    private int smallSigma0(int x) {
        return rotateRight(x, 7) ^ rotateRight(x, 18) ^ (x >>> 3);
    }

    private int smallSigma1(int x) {
        return rotateRight(x, 17) ^ rotateRight(x, 19) ^ (x >>> 10);
    }

    private int rotateRight(int value, int bits) {
        return (value >>> bits) | (value << (32 - bits));
    }
}