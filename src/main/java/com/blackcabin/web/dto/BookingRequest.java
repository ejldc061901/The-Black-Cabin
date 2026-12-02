package com.blackcabin.web.dto;

import com.blackcabin.domain.enums.PaymentProvider;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class BookingRequest {

    @NotBlank(message = "Please enter your full name.")
    @Size(max = 120, message = "Name is too long.")
    private String name;

    @NotBlank(message = "Please enter a phone number.")
    @Size(max = 40, message = "Phone number is too long.")
    private String phone;

    @NotBlank(message = "Please enter an email address.")
    @Email(message = "Please enter a valid email address.")
    @Size(max = 160, message = "Email is too long.")
    private String email;

    @Size(max = 1000, message = "Notes are too long.")
    private String notes;

    @NotNull(message = "Choose a check-in date.")
    @FutureOrPresent(message = "Check-in cannot be in the past.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate checkIn;

    @NotNull(message = "Choose a check-out date.")
    @FutureOrPresent(message = "Check-out cannot be in the past.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate checkOut;

    @Min(value = 1, message = "At least one guest is required.")
    @Max(value = 10, message = "Too many guests.")
    private int guests = 1;

    @NotNull(message = "Choose a payment method.")
    private PaymentProvider paymentProvider;

    @AssertTrue(message = "Please accept the house rules to reserve.")
    private boolean agree;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(LocalDate checkIn) {
        this.checkIn = checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public void setCheckOut(LocalDate checkOut) {
        this.checkOut = checkOut;
    }

    public int getGuests() {
        return guests;
    }

    public void setGuests(int guests) {
        this.guests = guests;
    }

    public PaymentProvider getPaymentProvider() {
        return paymentProvider;
    }

    public void setPaymentProvider(PaymentProvider paymentProvider) {
        this.paymentProvider = paymentProvider;
    }

    public boolean isAgree() {
        return agree;
    }

    public void setAgree(boolean agree) {
        this.agree = agree;
    }
}
