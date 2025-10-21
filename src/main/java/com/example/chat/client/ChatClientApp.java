package com.example.chat.client;

import com.example.chat.client.ChatController;
import com.example.chat.client.ChatModel;
import com.example.chat.client.NetworkClient;
import com.example.chat.client.ChatFrame;
import com.example.chat.client.LoginDialog;

import javax.swing.*;

public final class ChatClientApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            var model = new ChatModel();
            var net   = new NetworkClient();
            var ctl   = new ChatController(model, net);

            var frame = new ChatFrame(model);
            frame.setSendHandler(ctl::sendChat);

            LoginDialog[] dialogRef = new LoginDialog[1]; // mutable reference

            LoginDialog login = new LoginDialog(frame, res -> {
                boolean ok = ctl.login(res.host(), res.port(), res.username());
                if (!ok) {
                    JOptionPane.showMessageDialog(frame, "Login failed. Try again.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    frame.setVisible(true);
                    dialogRef[0].dispose();  // safely close the dialog
                }
            });
            dialogRef[0] = login;
            login.setVisible(true);

        });
    }
}
