package com.example.chat.server;

import com.example.chat.common.Message;
import com.example.chat.common.MessageType;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;
import java.util.*;

public final class ChatServer {

    private final int port;
    private final ExecutorService pool = Executors.newCachedThreadPool();
    private final Map<String, ClientSession> sessions = new ConcurrentHashMap<>();

    public ChatServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        try (ServerSocket ss = new ServerSocket(port)) {
            System.out.println("[Server] Listening on port " + port);
            while (true) {
                Socket s = ss.accept();
                pool.submit(() -> handleNewConnection(s));
            }
        } finally {
            pool.shutdownNow();
        }
    }

    private void handleNewConnection(Socket socket) {
        try {
            ClientSession temp = new ClientSession(socket);
            Message hello = temp.read(); // Expect HELLO
            if (hello == null || hello.type() != MessageType.HELLO || hello.from() == null || hello.from().isBlank()) {
                temp.write(Message.helloAck(false, "Invalid handshake."));
                temp.close();
                return;
            }
            String username = hello.from().trim();

            if (sessions.containsKey(username)) {
                temp.write(Message.helloAck(false, "Username already in use."));
                temp.close();
                return;
            }

            // Promote to live session
            sessions.put(username, temp);
            temp.setUsername(username);
            temp.write(Message.helloAck(true, null));
            broadcast(Message.system(username + " joined."), null);
            pushUserlist();

            // Read loop
            Message m;
            while ((m = temp.read()) != null) {
                if (m.type() == MessageType.BYE) break;
                if (m.type() == MessageType.CHAT && m.text() != null) {
                    broadcast(Message.chat(username, m.text()), username);
                }
            }
        } catch (IOException ignored) {
        } finally {
            cleanup(socket);
        }
    }

    private void broadcast(Message msg, String excludeUsername) {
        for (var e : sessions.entrySet()) {
            if (excludeUsername != null && excludeUsername.equals(e.getKey())) continue;
            e.getValue().writeSilently(msg);
        }
    }

    private void pushUserlist() {
        List<String> users = new ArrayList<>(sessions.keySet());
        users.sort(String::compareToIgnoreCase);
        Message ul = Message.userlist(users);
        broadcast(ul, null);
    }

    private void cleanup(Socket socket) {
        String gone = null;
        for (var e : sessions.entrySet()) {
            if (e.getValue().isSocket(socket)) {
                gone = e.getKey();
                sessions.remove(gone);
                e.getValue().close();
                break;
            }
        }
        if (gone != null) {
            broadcast(Message.system(gone + " left."), null);
            pushUserlist();
        }
    }

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 5555;
        new ChatServer(port).start();
    }
}
