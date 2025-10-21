package com.example.chat.common;

public enum MessageType {
    HELLO,        // client -> server {username}
    HELLO_ACK,    // server -> client {accepted, reason?}
    CHAT,         // both directions {from, text}
    SYSTEM,       // server -> client {text}
    USERLIST,     // server -> client {users: [..]}
    BYE           // either direction (closing)
}
