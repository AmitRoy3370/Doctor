package com.example.demo700.Model.NotificationModel;

import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "notifications")
public class Notification implements Serializable {

    private static final long serialVersionUID = 35L;

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private String id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "message", nullable = false)
    private String message;

    @Column(name = "read", nullable = false)
    private boolean read;

    @Column(name = "time_stamp", nullable = false)
    private Instant timeStamp = Instant.now();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "destinations", nullable = false, columnDefinition = "jsonb")
    private List<String> destinations = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "params", nullable = false, columnDefinition = "jsonb")
    private Map<String, String> params = new HashMap<>();

    @PrePersist
    public void generateId() {
        if (this.id == null || this.id.isBlank()) {
            this.id = java.util.UUID.randomUUID().toString();
        }
    }

    public Notification(String userId, String message, boolean read,
                        List<String> destinations, Map<String, String> params) {
        this.userId = userId;
        this.message = message;
        this.read = read;
        this.timeStamp = Instant.now();
        this.destinations = destinations;
        this.params = params;
    }

    public Notification() {
    }

    // getters / setters unchanged
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
    public Instant getTimeStamp() { return timeStamp; }
    public void setTimeStamp(Instant timeStamp) { this.timeStamp = timeStamp; }
    public List<String> getDestinations() { return destinations; }
    public void setDestinations(List<String> destinations) { this.destinations = destinations; }
    public Map<String, String> getParams() { return params; }
    public void setParams(Map<String, String> params) { this.params = params; }

    @Override
    public String toString() {
        return "Notification [id=" + id + ", userId=" + userId + ", message=" + message
                + ", read=" + read + ", timeStamp=" + timeStamp
                + ", destinations=" + destinations + ", params=" + params + "]";
    }
}
