package com.example.demo700.Model.ChatModels;

import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.Id;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Table(name="\"group_message\"")
@Entity
public class GroupMessage implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 94L;

	@Id
	@Column(name = "id", updatable = false, nullable = false)
	private String id;

	@Column(name = "group_id", updatable = true, nullable = false)
	private String groupId;

	@Column(name = "sender_id", updatable = true, nullable = false)
	private String senderId;

	@Column(name = "content", updatable = true, nullable = false)
	private String content;

	@Column(name = "time_stamp", updatable = true, nullable = false)
	private Instant timestamp;

	@Column(name = "read_by", updatable = true, nullable = false, columnDefinition="text[]")
	private Set<String> readBy = new HashSet<>(); // যারা মেসেজ পড়েছেন তাদের আইডি

	@Column(name = "edited", updatable = true, nullable = false)
	private boolean edited = false;
	@Column(name = "edited_at", updatable = true, nullable = false)
	private Instant editedAt = Instant.now();

	public GroupMessage() {
		this.timestamp = Instant.now();
	}

	public GroupMessage(String groupId, String senderId, String content) {
		this.groupId = groupId;
		this.senderId = senderId;
		this.content = content;
		this.timestamp = Instant.now();
		this.readBy = new HashSet<>();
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

	public String getGroupId() {
		return groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getSenderId() {
		return senderId;
	}

	public void setSenderId(String senderId) {
		this.senderId = senderId;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public Instant getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(Instant timestamp) {
		this.timestamp = timestamp;
	}

	public Set<String> getReadBy() {
		return readBy;
	}

	public void setReadBy(Set<String> readBy) {
		this.readBy = readBy;
	}

	public boolean isEdited() {
		return edited;
	}

	public void setEdited(boolean edited) {
		this.edited = edited;
	}

	public Instant getEditedAt() {
		return editedAt;
	}

	public void setEditedAt(Instant editedAt) {
		this.editedAt = editedAt;
	}

	@Override
	public String toString() {
		return "GroupMessage [id=" + id + ", groupId=" + groupId + ", senderId=" + senderId + ", content=" + content
				+ ", timestamp=" + timestamp + ", readBy=" + readBy + ", edited=" + edited + ", editedAt=" + editedAt
				+ "]";
	}

}
