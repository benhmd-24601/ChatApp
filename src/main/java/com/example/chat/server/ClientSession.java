package com.example.chat.server;

import com.example.chat.common.Message;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

final class ClientSession implements Closeable {
    private final Socket socket;
    private final BufferedReader in;
    private final BufferedWriter out;
    private volatile String username;

    ClientSession(Socket socket) throws IOException {
        this.socket = socket;
        this.in  = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
    }

    void setUsername(String u) { this.username = u; }

    Message read() throws IOException {
        String line = in.readLine();
        if (line == null) return null;
        return Message.fromJson(line);
    }

    void write(Message msg) throws IOException {
        out.write(msg.toJson());
        out.write("\n");
        out.flush();
    }

    void writeSilently(Message msg) {
        try { write(msg); } catch (IOException ignored) { }
    }

    boolean isSocket(Socket s) { return this.socket == s; }

    @Override public void close() {
        try { socket.close(); } catch (IOException ignored) { }
    }
}
