package com.example.chat.client;

import com.example.chat.client.ChatModel;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

public final class ChatFrame extends JFrame implements PropertyChangeListener {

    private final JTextArea chatArea = new JTextArea();
    private final DefaultListModel<String> userListModel = new DefaultListModel<>();
    private final JList<String> userList = new JList<>(userListModel);
    private final JTextField input = new JTextField();

    public interface SendHandler { void onSend(String text); }
    private SendHandler sendHandler = s -> {};

    public ChatFrame(ChatModel model) {
        super("Chat");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);

        var left = new JScrollPane(chatArea);
        var right = new JScrollPane(userList);
        right.setPreferredSize(new Dimension(160, 0));

        var center = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        center.setResizeWeight(0.8);

        var sendBtn = new JButton("Send");
        sendBtn.addActionListener(e -> sendInput());
        input.addActionListener(e -> sendInput());

        var bottom = new JPanel(new BorderLayout(6,6));
        bottom.add(input, BorderLayout.CENTER);
        bottom.add(sendBtn, BorderLayout.EAST);

        var root = new JPanel(new BorderLayout(8,8));
        root.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        root.add(center, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
        setSize(720, 480);
        setLocationRelativeTo(null);

        model.addPropertyChangeListener(this);
        // initialize with any existing data
        updateMessages(model.getMessages());
        updateUsers(model.getUsers());
    }

    public void setSendHandler(SendHandler h) { this.sendHandler = h; }

    private void sendInput() {
        String text = input.getText().trim();
        if (!text.isBlank()) {
            sendHandler.onSend(text);
            input.setText("");
        }
    }

    @Override public void propertyChange(PropertyChangeEvent evt) {
        switch (evt.getPropertyName()) {
            case "messages" -> updateMessages((List<String>) evt.getNewValue());
            case "users"    -> updateUsers((List<String>) evt.getNewValue());
            case "username" -> setTitle("Chat — " + evt.getNewValue());
        }
    }

    private void updateMessages(List<String> msgs) {
        chatArea.setText(String.join("\n", msgs));
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    private void updateUsers(List<String> users) {
        userListModel.clear();
        for (String u : users) userListModel.addElement(u);
    }
}
