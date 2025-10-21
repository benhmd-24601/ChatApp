package com.example.chat.client;

import com.example.chat.common.Message;
import com.example.chat.common.MessageType;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class NetworkClient implements AutoCloseable {

    private Socket socket;
    private BufferedReader in;
    private BufferedWriter out;
    private ExecutorService reader = Executors.newSingleThreadExecutor();

    private Consumer<String> onSystem = s -> {};
    private BiConsumer<String,String> onChat = (f,t)->{};
    private Consumer<List<String>> onUsers = l -> {};
    private Consumer<String> onDisconnected = r -> {};

    public void onSystem(Consumer<String> c) { this.onSystem = Objects.requireNonNull(c); }
    public void onChat(BiConsumer<String,String> c) { this.onChat = Objects.requireNonNull(c); }
    public void onUsers(Consumer<List<String>> c) { this.onUsers = Objects.requireNonNull(c); }
    public void onDisconnected(Consumer<String> c) { this.onDisconnected = Objects.requireNonNull(c); }

    public boolean connect(String host, int port, String username) {
        close(); // ensure clean slate
        try {
            socket = new Socket(host, port);
            in  = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));

            // HELLO handshake
            write(Message.hello(username));
            Message ack = read();
            if (ack == null || ack.type() != MessageType.HELLO_ACK || Boolean.FALSE.equals(ack.accepted())) {
                String reason = ack == null ? "No response" : ack.reason();
                close();
                onDisconnected.accept("Login rejected: " + reason);
                return false;
            }

            // Start reader loop
            reader.submit(this::readLoop);
            return true;
        } catch (IOException e) {
            close();
            onDisconnected.accept("Connection failed: " + e.getMessage());
            return false;
        }
    }

    public void send(Message msg) {
        try {
            write(msg);
        } catch (IOException e) {
            onDisconnected.accept("Send failed: " + e.getMessage());
            close();
        }
    }

    private void readLoop() {
        try {
            Message m;
            while ((m = read()) != null) {
                switch (m.type()) {
                    case SYSTEM -> onSystem.accept(m.text());
                    case CHAT   -> onChat.accept(m.from(), m.text());
                    case USERLIST -> onUsers.accept(m.users());
                    default -> {} // ignore others
                }
            }
        } catch (IOException ignored) {
        } finally {
            onDisconnected.accept(null);
            close();
        }
    }

    private Message read() throws IOException {
        String line = in.readLine();
        if (line == null) return null;
        return Message.fromJson(line);
    }

    private void write(Message msg) throws IOException {
        out.write(msg.toJson());
        out.write("\n");
        out.flush();
    }

    @Override public void close() {
        try { if (socket != null && !socket.isClosed()) socket.close(); } catch (IOException ignored) {}
        socket = null; in = null; out = null;
    }
}
