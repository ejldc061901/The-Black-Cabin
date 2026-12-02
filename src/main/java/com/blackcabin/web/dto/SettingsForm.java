package com.blackcabin.web.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class SettingsForm {

    @NotNull(message = "Base rate is required.")
    @DecimalMin(value = "0", message = "Base rate cannot be negative.")
    private BigDecimal baseRate;

    @NotNull(message = "Cleaning fee is required.")
    @DecimalMin(value = "0", message = "Cleaning fee cannot be negative.")
    private BigDecimal cleaningFee;

    @NotNull(message = "Service fee is required.")
    @DecimalMin(value = "0", message = "Service fee cannot be negative.")
    @DecimalMax(value = "50", message = "Service fee must be 50% or less.")
    private BigDecimal serviceFeePct;

    @DecimalMin(value = "0", message = "Weekend surcharge cannot be negative.")
    @DecimalMax(value = "100", message = "Weekend surcharge must be 100% or less.")
    private BigDecimal weekendSurchargePct = BigDecimal.ZERO;

    @NotBlank(message = "Check-in time is required.")
    @Size(max = 16)
    private String checkInTime;

    @NotBlank(message = "Check-out time is required.")
    @Size(max = 16)
    private String checkOutTime;

    @Min(value = 1, message = "At least one guest must be allowed.")
    @Max(value = 10, message = "Maximum guests cannot exceed 10.")
    private int maxGuests;

    public BigDecimal getBaseRate() {
        return baseRate;
    }

    public void setBaseRate(BigDecimal baseRate) {
        this.baseRate = baseRate;
    }

    public BigDecimal getCleaningFee() {
        return cleaningFee;
    }

    public void setCleaningFee(BigDecimal cleaningFee) {
        this.cleaningFee = cleaningFee;
    }

    public BigDecimal getServiceFeePct() {
        return serviceFeePct;
    }

    public void setServiceFeePct(BigDecimal serviceFeePct) {
        this.serviceFeePct = serviceFeePct;
    }

    public BigDecimal getWeekendSurchargePct() {
        return weekendSurchargePct;
    }

    public void setWeekendSurchargePct(BigDecimal weekendSurchargePct) {
        this.weekendSurchargePct = weekendSurchargePct;
    }

    public String getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(String checkInTime) {
        this.checkInTime = checkInTime;
    }

    public String getCheckOutTime() {
        return checkOutTime;
    }

    public void setCheckOutTime(String checkOutTime) {
        this.checkOutTime = checkOutTime;
    }

    public int getMaxGuests() {
        return maxGuests;
    }

    public void setMaxGuests(int maxGuests) {
        this.maxGuests = maxGuests;
    }
}
