package com.example.demo700.Model.ChatModels;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;              // <-- JPA Id, not Spring Data
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "chat_message")              // <-- fixed, no escaped quotes
public class ChatMessage implements Serializable {

    private static final long serialVersionUID = 32L;

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private String id;

    @Column(name = "sender", updatable = true, nullable = false)
    private String sender;

    @Column(name = "receiver", updatable = true, nullable = false)
    private String receiver;

    @Column(name = "content", updatable = true, nullable = false)
    private String content;

    @Column(name = "time_stamp", updatable = true, nullable = false)
    private Instant timeStamp = Instant.now();

    public ChatMessage(String sender, String receiver, String content) {
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.timeStamp = Instant.now();
    }

    public ChatMessage() {
    }

    @PrePersist
    public void generateId() {
        if (this.id == null || this.id.isBlank()) {
            setId(UUID.randomUUID().toString());
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }

    public String getReceiver() { return receiver; }
    public void setReceiver(String receiver) { this.receiver = receiver; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Instant getTimeStamp() { return timeStamp; }
    public void setTimeStamp(Instant timeStamp) { this.timeStamp = timeStamp; }

    @Override
    public String toString() {
        return "ChatMessage [id=" + id + ", sender=" + sender + ", receiver=" + receiver
                + ", content=" + content + ", timeStamp=" + timeStamp + "]";
    }
}
