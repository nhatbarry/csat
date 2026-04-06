package com.csat.aes.app;

import com.csat.aes.ui.FileTransferFrame;

import javax.swing.SwingUtilities;

public final class SwingMain {
    private SwingMain() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FileTransferFrame frame = new FileTransferFrame();
            frame.setVisible(true);
        });
    }
}