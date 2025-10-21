package com.example.chat.client;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public final class LoginDialog extends JDialog {
    private final JTextField hostField = new JTextField("127.0.0.1");
    private final JTextField portField = new JTextField("5555");
    private final JTextField userField = new JTextField();

    public LoginDialog(Frame owner, Consumer<LoginResult> onSubmit) {
        super(owner, "Login", true);

        var form = new JPanel(new GridLayout(0,2,8,8));
        form.add(new JLabel("Host:")); form.add(hostField);
        form.add(new JLabel("Port:")); form.add(portField);
        form.add(new JLabel("Username:")); form.add(userField);

        var btnLogin = new JButton("Connect");
        btnLogin.addActionListener(e -> {
            try {
                var res = new LoginResult(hostField.getText().trim(),
                        Integer.parseInt(portField.getText().trim()),
                        userField.getText().trim());
                onSubmit.accept(res);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        var root = new JPanel(new BorderLayout(10,10));
        root.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        root.add(form, BorderLayout.CENTER);
        root.add(btnLogin, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(btnLogin);
        pack();
        setLocationRelativeTo(owner);
    }

    public record LoginResult(String host, int port, String username) {}
}
