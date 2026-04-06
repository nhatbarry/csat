package com.csat.aes.ui;

import com.csat.aes.transfer.FileTransferReceiver;
import com.csat.aes.transfer.FileTransferSender;
import com.csat.aes.transfer.ReceiveResult;
import com.csat.aes.transfer.SendResult;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JComboBox;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

public final class FileTransferFrame extends JFrame {
    public FileTransferFrame() {
        setTitle("AES File Transfer - Swing");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(760, 500));
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Gui file", createSenderPanel());
        tabs.addTab("Nhan file", createReceiverPanel());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createSenderPanel() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JTextField hostField = new JTextField("127.0.0.1", 25);
        JTextField portField = new JTextField("5000", 10);
        JTextField fileField = new JTextField(28);
        JPasswordField passwordField = new JPasswordField(20);
        JComboBox<String> keySizeCombo = new JComboBox<>(new String[]{"128", "192", "256"});
        keySizeCombo.setSelectedItem("256");

        JButton browseBtn = new JButton("Chon file");
        JButton sendBtn = new JButton("Ma hoa va Gui");

        form.add(createLine("Host may nhan:", hostField));
        form.add(Box.createVerticalStrut(6));
        form.add(createLine("Port:", portField));
        form.add(Box.createVerticalStrut(6));
        form.add(createFileLine("File can gui:", fileField, browseBtn));
        form.add(Box.createVerticalStrut(6));
        form.add(createLine("Mat khau AES:", passwordField));
        form.add(Box.createVerticalStrut(6));
        form.add(createLine("Do dai khoa:", keySizeCombo));
        form.add(Box.createVerticalStrut(10));

        JPanel sendAction = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        sendAction.add(sendBtn);
        form.add(sendAction);

        JTextArea logArea = createLogArea();
        root.add(form, BorderLayout.NORTH);
        root.add(new JScrollPane(logArea), BorderLayout.CENTER);

        browseBtn.addActionListener(e -> chooseInputFile(fileField));
        sendBtn.addActionListener(e -> sendFileAction(hostField, portField, fileField, passwordField, keySizeCombo, sendBtn, logArea));

        return root;
    }

    private JPanel createReceiverPanel() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JTextField portField = new JTextField("5000", 10);
        JTextField saveDirField = new JTextField(28);
        saveDirField.setText(Path.of("received").toAbsolutePath().toString());
        JPasswordField passwordField = new JPasswordField(20);

        JButton browseDirBtn = new JButton("Chon thu muc");
        JButton receiveBtn = new JButton("Lang nghe va Nhan 1 file");

        form.add(createLine("Port lang nghe:", portField));
        form.add(Box.createVerticalStrut(6));
        form.add(createFileLine("Thu muc luu file:", saveDirField, browseDirBtn));
        form.add(Box.createVerticalStrut(6));
        form.add(createLine("Mat khau AES:", passwordField));
        form.add(Box.createVerticalStrut(10));

        JPanel receiveAction = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        receiveAction.add(receiveBtn);
        form.add(receiveAction);

        JTextArea logArea = createLogArea();
        root.add(form, BorderLayout.NORTH);
        root.add(new JScrollPane(logArea), BorderLayout.CENTER);

        browseDirBtn.addActionListener(e -> chooseOutputDirectory(saveDirField));
        receiveBtn.addActionListener(e -> receiveFileAction(portField, saveDirField, passwordField, receiveBtn, logArea));

        return root;
    }

    private JPanel createLine(String labelText, java.awt.Component field) {
        JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JLabel label = new JLabel(labelText);
        label.setPreferredSize(new Dimension(130, 26));
        line.add(label);
        line.add(field);
        return line;
    }

    private JPanel createFileLine(String labelText, JTextField field, JButton browseBtn) {
        JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JLabel label = new JLabel(labelText);
        label.setPreferredSize(new Dimension(130, 26));
        line.add(label);
        line.add(field);
        line.add(browseBtn);
        return line;
    }

    private JTextArea createLogArea() {
        JTextArea logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        return logArea;
    }

    private void chooseInputFile(JTextField fileField) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chon file de gui");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setFileFilter(new FileNameExtensionFilter("Tat ca file", "*"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            fileField.setText(chooser.getSelectedFile().toPath().toString());
        }
    }

    private void chooseOutputDirectory(JTextField saveDirField) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chon thu muc luu file nhan");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            saveDirField.setText(chooser.getSelectedFile().toPath().toString());
        }
    }

    private void sendFileAction(JTextField hostField,
                                JTextField portField,
                                JTextField fileField,
                                JPasswordField passwordField,
                                JComboBox<String> keySizeCombo,
                                JButton sendBtn,
                                JTextArea logArea) {
        String host = hostField.getText().trim();
        int port = parsePort(portField.getText());
        if (port == -1) {
            showInvalidPort();
            return;
        }

        int aesKeyBits = parseAesKeyBits(keySizeCombo);
        if (aesKeyBits == -1) {
            showInvalidAesKeySize();
            return;
        }

        if (fileField.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Ban chua chon file.", "Thong bao", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Path inputFile = Path.of(fileField.getText().trim());
        char[] password = passwordField.getPassword();
        if (password.length == 0) {
            JOptionPane.showMessageDialog(this, "Mat khau khong duoc de trong.", "Thong bao", JOptionPane.WARNING_MESSAGE);
            return;
        }

        appendLog(logArea, "Dang ma hoa va gui file (AES-" + aesKeyBits + ")...\n");
        sendBtn.setEnabled(false);

        SwingWorker<SendResult, Void> worker = new SwingWorker<>() {
            @Override
            protected SendResult doInBackground() throws Exception {
                FileTransferSender sender = new FileTransferSender();
                return sender.sendEncryptedFile(inputFile, host, port, password, aesKeyBits);
            }

            @Override
            protected void done() {
                try {
                    SendResult result = get();
                    appendLog(logArea, "Gui file thanh cong.\n");
                    appendLog(logArea, "Van ban sau khi ma hoa (Base64): " + result.encryptedPreview() + "\n");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    appendLog(logArea, "Tien trinh gui bi ngat.\n");
                } catch (ExecutionException ex) {
                    appendLog(logArea, "Gui file that bai: " + ex.getCause().getMessage() + "\n");
                } finally {
                    Arrays.fill(password, '\0');
                    sendBtn.setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private void receiveFileAction(JTextField portField,
                                   JTextField saveDirField,
                                   JPasswordField passwordField,
                                   JButton receiveBtn,
                                   JTextArea logArea) {
        int port = parsePort(portField.getText());
        if (port == -1) {
            showInvalidPort();
            return;
        }

        if (saveDirField.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Ban chua chon thu muc luu.", "Thong bao", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Path outputDir = Path.of(saveDirField.getText().trim());
        char[] password = passwordField.getPassword();
        if (password.length == 0) {
            JOptionPane.showMessageDialog(this, "Mat khau khong duoc de trong.", "Thong bao", JOptionPane.WARNING_MESSAGE);
            return;
        }

        appendLog(logArea, "Dang lang nghe tren port " + port + "...\n");
        receiveBtn.setEnabled(false);

        SwingWorker<ReceiveResult, Void> worker = new SwingWorker<>() {
            @Override
            protected ReceiveResult doInBackground() throws Exception {
                FileTransferReceiver receiver = new FileTransferReceiver();
                return receiver.receiveAndDecryptOnce(port, outputDir, password);
            }

            @Override
            protected void done() {
                try {
                    ReceiveResult result = get();
                    appendLog(logArea, "Nhan va giai ma thanh cong tu " + result.senderAddress() + "\n");
                    appendLog(logArea, "File da luu: " + result.outputFile() + "\n");
                    appendLog(logArea, "Van ban goc: " + result.plaintextPreview() + "\n");
                    appendLog(logArea, "Van ban da ma hoa (Base64): " + result.encryptedPreview() + "\n");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    appendLog(logArea, "Tien trinh nhan bi ngat.\n");
                } catch (ExecutionException ex) {
                    appendLog(logArea, "Nhan file that bai: " + ex.getCause().getMessage() + "\n");
                } finally {
                    Arrays.fill(password, '\0');
                    receiveBtn.setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private int parsePort(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private int parseAesKeyBits(JComboBox<String> keySizeCombo) {
        Object selected = keySizeCombo.getSelectedItem();
        if (selected == null) {
            return -1;
        }

        try {
            int value = Integer.parseInt(selected.toString().trim());
            if (value == 128 || value == 192 || value == 256) {
                return value;
            }
            return -1;
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private void showInvalidPort() {
        JOptionPane.showMessageDialog(this,
                "Port khong hop le. Vui long nhap so trong khoang 1..65535.",
                "Loi",
                JOptionPane.ERROR_MESSAGE);
    }

    private void showInvalidAesKeySize() {
        JOptionPane.showMessageDialog(this,
                "Do dai khoa AES khong hop le. Chi duoc 128, 192 hoac 256.",
                "Loi",
                JOptionPane.ERROR_MESSAGE);
    }

    private void appendLog(JTextArea area, String message) {
        area.append(message);
        area.setCaretPosition(area.getDocument().getLength());
    }
}