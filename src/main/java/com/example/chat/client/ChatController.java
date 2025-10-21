package com.example.chat.client;

import com.example.chat.client.NetworkClient;
import com.example.chat.common.Message;

import java.util.Objects;

public final class ChatController implements AutoCloseable {
    private final ChatModel model;
    private final NetworkClient net;

    public ChatController(ChatModel model, NetworkClient net) {
        this.model = Objects.requireNonNull(model);
        this.net = Objects.requireNonNull(net);

        // Wire network callbacks → model
        net.onSystem(this::onSystem);
        net.onChat(this::onChat);
        net.onUsers(model::setUsers);
        net.onDisconnected(this::onDisconnected);
    }

    public boolean login(String host, int port, String username) {
        if (username == null || username.isBlank()) return false;
        boolean ok = net.connect(host, port, username.trim());
        if (ok) model.setUsername(username.trim());
        return ok;
    }

    public void sendChat(String text) {
        if (text == null || text.isBlank()) return;

        // Immediately show my own message in the model
        model.addMessage(model.getUsername() + ": " + text);

        // Then send it to the server
        net.send(Message.chat(model.getUsername(), text));
    }

    private void onSystem(String text) { model.addMessage("[SYSTEM] " + text); }
    private void onChat(String from, String text) { model.addMessage(from + ": " + text); }

    private void onDisconnected(String reason) {
        model.addMessage("[SYSTEM] Disconnected: " + (reason == null ? "connection closed" : reason));
    }

    @Override public void close() { net.close(); }
}
