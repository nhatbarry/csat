package com.csat.aes.cli;

import com.csat.aes.config.CryptoParameters;

import java.nio.file.Path;
import java.util.Locale;

public record CliArguments(Operation operation, Path inputFile, Path outputFile, char[] password, int aesKeyBits) {
    public enum Operation {
        ENCRYPT,
        DECRYPT
    }

    public static CliArguments parse(String[] args) {
        if (args.length == 0) {
            throw new IllegalArgumentException("Thieu lenh encrypt/decrypt.");
        }

        Operation operation = parseOperation(args[0]);

        if (operation == Operation.ENCRYPT && (args.length != 4 && args.length != 5)) {
            throw new IllegalArgumentException("Lenh encrypt can 4 hoac 5 tham so.");
        }
        if (operation == Operation.DECRYPT && args.length != 4) {
            throw new IllegalArgumentException("Lenh decrypt can dung 4 tham so.");
        }

        Path inputFile = Path.of(args[1]);
        Path outputFile = Path.of(args[2]);
        char[] password = args[3].toCharArray();

        if (password.length == 0) {
            throw new IllegalArgumentException("Mat khau khong duoc de trong.");
        }

        int aesKeyBits = CryptoParameters.DEFAULT_AES_KEY_BITS;
        if (operation == Operation.ENCRYPT && args.length == 5) {
            aesKeyBits = parseAesKeyBits(args[4]);
        }

        return new CliArguments(operation, inputFile, outputFile, password, aesKeyBits);
    }

    public static void printUsage() {
        System.out.println("Su dung:");
        System.out.println("  java -cp target/classes com.csat.aes.app.Main encrypt <inputFile> <encryptedFile> <password> [128|192|256]");
        System.out.println("  java -cp target/classes com.csat.aes.app.Main decrypt <encryptedFile> <outputFile> <password>");
    }

    private static int parseAesKeyBits(String raw) {
        try {
            int value = Integer.parseInt(raw.trim());
            if (!CryptoParameters.isSupportedAesKeyBits(value)) {
                throw new IllegalArgumentException("Do dai khoa AES phai la 128, 192 hoac 256");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Do dai khoa AES phai la 128, 192 hoac 256");
        }
    }

    private static Operation parseOperation(String rawOperation) {
        String normalized = rawOperation.toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "encrypt" -> Operation.ENCRYPT;
            case "decrypt" -> Operation.DECRYPT;
            default -> throw new IllegalArgumentException("Lenh khong hop le: " + rawOperation);
        };
    }
}