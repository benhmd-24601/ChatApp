package com.example.chat.common;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public final class Message {
    private static final Gson GSON = new Gson();

    @SerializedName("type")    private final MessageType type;
    @SerializedName("from")    private final String from;
    @SerializedName("text")    private final String text;
    @SerializedName("users")   private final List<String> users;
    @SerializedName("accepted")private final Boolean accepted;
    @SerializedName("reason")  private final String reason;

    private Message(MessageType type, String from, String text, List<String> users,
                    Boolean accepted, String reason) {
        this.type = type;
        this.from = from;
        this.text = text;
        this.users = users;
        this.accepted = accepted;
        this.reason = reason;
    }

    public static Message hello(String username)            { return new Message(MessageType.HELLO, username, null, null, null, null); }
    public static Message helloAck(boolean ok, String why)  { return new Message(MessageType.HELLO_ACK, null, null, null, ok, why); }
    public static Message chat(String from, String text)    { return new Message(MessageType.CHAT, from, text, null, null, null); }
    public static Message system(String text)               { return new Message(MessageType.SYSTEM, null, text, null, null, null); }
    public static Message userlist(List<String> users)      { return new Message(MessageType.USERLIST, null, null, users, null, null); }
    public static Message bye()                             { return new Message(MessageType.BYE, null, null, null, null, null); }

    public MessageType type()    { return type; }
    public String from()         { return from; }
    public String text()         { return text; }
    public List<String> users()  { return users; }
    public Boolean accepted()    { return accepted; }
    public String reason()       { return reason; }

    public String toJson()       { return GSON.toJson(this); }
    public static Message fromJson(String json) { return GSON.fromJson(json, Message.class); }
}
