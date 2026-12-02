package com.blackcabin.domain.entity;

import com.blackcabin.domain.enums.BookingStatus;
import com.blackcabin.domain.enums.PaymentProvider;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 20)
    private String ref;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 40)
    private String phone;

    @Column(nullable = false, length = 160)
    private String email;

    @Column(length = 1000)
    private String notes;

    @Column(name = "check_in", nullable = false)
    private LocalDate checkIn;

    @Column(name = "check_out", nullable = false)
    private LocalDate checkOut;

    @Column(nullable = false)
    private int guests;

    @Column(nullable = false)
    private int nights;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_provider", nullable = false, length = 24)
    private PaymentProvider paymentProvider;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private BookingStatus status;

    @Column(name = "external_checkout_id", length = 255)
    private String externalCheckoutId;

    @Column(name = "hold_expires_at")
    private Instant holdExpiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Booking() {
    }

    public Booking(String ref, String name, String phone, String email, String notes,
                   LocalDate checkIn, LocalDate checkOut, int guests, int nights,
                   BigDecimal total, PaymentProvider paymentProvider) {
        this.id = UUID.randomUUID();
        this.ref = ref;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.notes = notes;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.guests = guests;
        this.nights = nights;
        this.total = total;
        this.paymentProvider = paymentProvider;
        this.status = BookingStatus.PENDING;
        this.holdExpiresAt = Instant.now().plus(java.time.Duration.ofMinutes(15));
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void markConfirmed() {
        this.status = BookingStatus.CONFIRMED;
        this.holdExpiresAt = null;
    }

    public void cancel() {
        this.status = BookingStatus.CANCELLED;
        this.holdExpiresAt = null;
    }

    public void expire() {
        this.status = BookingStatus.EXPIRED;
        this.holdExpiresAt = null;
    }

    public boolean holdsDates(Instant now) {
        return status == BookingStatus.CONFIRMED
                || (status == BookingStatus.PENDING && holdExpiresAt != null && holdExpiresAt.isAfter(now));
    }

    public UUID getId() {
        return id;
    }

    public String getRef() {
        return ref;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public int getGuests() {
        return guests;
    }

    public int getNights() {
        return nights;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public PaymentProvider getPaymentProvider() {
        return paymentProvider;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public String getExternalCheckoutId() {
        return externalCheckoutId;
    }

    public void setExternalCheckoutId(String externalCheckoutId) {
        this.externalCheckoutId = externalCheckoutId;
    }

    public Instant getHoldExpiresAt() {
        return holdExpiresAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
