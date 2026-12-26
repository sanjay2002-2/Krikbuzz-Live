package com.example.krikbuzz.match;

import jakarta.persistence.*;

@Entity
@Table(name = "chat_messages")
public class ChatMessage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
    Long userId;
    String name;
    @Column(length = 200) String text;
}
