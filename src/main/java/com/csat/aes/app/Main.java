package com.csat.aes.app;

import com.csat.aes.cli.CliArguments;
import com.csat.aes.crypto.AesFileCryptor;
import com.csat.aes.crypto.AuthenticationException;

import java.util.Arrays;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        CliArguments cli;
        try {
            cli = CliArguments.parse(args);
        } catch (IllegalArgumentException ex) {
            System.err.println(ex.getMessage());
            CliArguments.printUsage();
            return;
        }

        AesFileCryptor cryptor = new AesFileCryptor();
        try {
            switch (cli.operation()) {
                case ENCRYPT -> {
                    cryptor.encryptFile(cli.inputFile(), cli.outputFile(), cli.password(), cli.aesKeyBits());
                    System.out.println("Ma hoa thanh cong: " + cli.outputFile());
                }
                case DECRYPT -> {
                    cryptor.decryptFile(cli.inputFile(), cli.outputFile(), cli.password());
                    System.out.println("Giai ma thanh cong: " + cli.outputFile());
                }
            }
        } catch (AuthenticationException ex) {
            System.err.println("Sai mat khau hoac file da bi thay doi.");
        } catch (Exception ex) {
            System.err.println("Loi: " + ex.getMessage());
        } finally {
            Arrays.fill(cli.password(), '\0');
        }
    }
}