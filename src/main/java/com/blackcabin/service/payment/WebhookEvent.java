package com.blackcabin.service.payment;

public record WebhookEvent(String eventId, String bookingRef, boolean paid) {
}
