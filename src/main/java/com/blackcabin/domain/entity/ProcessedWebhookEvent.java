package com.blackcabin.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

@Entity
@Table(name = "processed_webhook_events",
        uniqueConstraints = @UniqueConstraint(name = "uq_webhook_event", columnNames = {"provider", "event_id"}))
public class ProcessedWebhookEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 24)
    private String provider;

    @Column(name = "event_id", nullable = false, length = 255)
    private String eventId;

    @Column(name = "received_at", nullable = false, updatable = false)
    private Instant receivedAt;

    protected ProcessedWebhookEvent() {
    }

    public ProcessedWebhookEvent(String provider, String eventId) {
        this.provider = provider;
        this.eventId = eventId;
    }

    @PrePersist
    void onCreate() {
        this.receivedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getProvider() {
        return provider;
    }

    public String getEventId() {
        return eventId;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }
}
