package com.example.demo700.Model.ChatModels;

import java.io.Serializable;
import java.util.UUID;

import jakarta.persistence.Id;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Table(name="\"readable_chat\"")
@Entity
public class ReadableChat implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 33L;


	@Id
	@Column(name = "id", updatable = false, nullable = false)
	private String id;

	@Column(name = "chat_id", updatable = true, nullable = false)
	private String chatId;

	@Column(name = "read", updatable = true, nullable = false)
	private boolean read;

	public ReadableChat(String chatId, boolean read) {
		super();
		this.chatId = chatId;
		this.read = read;
	}

	public ReadableChat() {
		super();
	}

	@PrePersist
	public void generateId() {

		setId(UUID.randomUUID().toString());

	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getChatId() {
		return chatId;
	}

	public void setChatId(String chatId) {
		this.chatId = chatId;
	}

	public boolean isRead() {
		return read;
	}

	public void setRead(boolean read) {
		this.read = read;
	}

	@Override
	public String toString() {
		return "ReadableChat [id=" + id + ", chatId=" + chatId + ", isRead=" + read + "]";
	}

}
