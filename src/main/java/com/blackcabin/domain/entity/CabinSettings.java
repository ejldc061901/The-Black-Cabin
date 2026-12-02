package com.blackcabin.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "cabin_settings")
public class CabinSettings {

    public static final long SINGLETON_ID = 1L;

    @Id
    private Long id;

    @Column(name = "base_rate", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseRate;

    @Column(name = "cleaning_fee", nullable = false, precision = 12, scale = 2)
    private BigDecimal cleaningFee;

    @Column(name = "service_fee_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal serviceFeePct;

    @Column(name = "weekend_surcharge_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal weekendSurchargePct;

    @Column(name = "check_in_time", nullable = false, length = 16)
    private String checkInTime;

    @Column(name = "check_out_time", nullable = false, length = 16)
    private String checkOutTime;

    @Column(name = "max_guests", nullable = false)
    private int maxGuests;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected CabinSettings() {
    }

    public CabinSettings(BigDecimal baseRate, BigDecimal cleaningFee, BigDecimal serviceFeePct,
                         BigDecimal weekendSurchargePct, String checkInTime, String checkOutTime,
                         int maxGuests) {
        this.id = SINGLETON_ID;
        this.baseRate = baseRate;
        this.cleaningFee = cleaningFee;
        this.serviceFeePct = serviceFeePct;
        this.weekendSurchargePct = weekendSurchargePct;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.maxGuests = maxGuests;
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getBaseRate() {
        return baseRate;
    }

    public BigDecimal getCleaningFee() {
        return cleaningFee;
    }

    public BigDecimal getServiceFeePct() {
        return serviceFeePct;
    }

    public BigDecimal getWeekendSurchargePct() {
        return weekendSurchargePct;
    }

    public String getCheckInTime() {
        return checkInTime;
    }

    public String getCheckOutTime() {
        return checkOutTime;
    }

    public int getMaxGuests() {
        return maxGuests;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void update(BigDecimal baseRate, BigDecimal cleaningFee, BigDecimal serviceFeePct,
                       BigDecimal weekendSurchargePct, String checkInTime, String checkOutTime,
                       int maxGuests) {
        this.baseRate = baseRate;
        this.cleaningFee = cleaningFee;
        this.serviceFeePct = serviceFeePct;
        this.weekendSurchargePct = weekendSurchargePct;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.maxGuests = maxGuests;
    }
}
