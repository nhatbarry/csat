package com.csat.aes.transfer;

public final class TransferProtocol {
    public static final int MAGIC = 0x46543130; // "FT10"
    public static final int BUFFER_SIZE = 8 * 1024;

    private TransferProtocol() {
    }
}