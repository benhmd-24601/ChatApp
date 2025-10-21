package com.example.chat.client;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.*;

public final class ChatModel {
    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);
    private final List<String> messages = new ArrayList<>();
    private List<String> users = List.of();
    private String username;

    public void setUsername(String name) {
        String old = this.username;
        this.username = name;
        pcs.firePropertyChange("username", old, name);
    }

    public String getUsername() { return username; }

    public void addMessage(String msg) {
        messages.add(msg);
        pcs.firePropertyChange("messages", null, List.copyOf(messages));
    }

    public List<String> getMessages() { return List.copyOf(messages); }

    public void setUsers(List<String> newUsers) {
        List<String> old = this.users;
        this.users = List.copyOf(newUsers);
        pcs.firePropertyChange("users", old, this.users);
    }

    public List<String> getUsers() { return users; }

    public void addPropertyChangeListener(PropertyChangeListener l) {
        pcs.addPropertyChangeListener(l);
    }
}
