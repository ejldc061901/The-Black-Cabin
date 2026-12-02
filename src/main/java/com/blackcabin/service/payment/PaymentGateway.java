package com.blackcabin.service.payment;

import com.blackcabin.domain.entity.Booking;
import com.blackcabin.domain.enums.PaymentProvider;
import com.blackcabin.domain.value.Quote;
import org.springframework.http.HttpHeaders;

/**
 * Payment gateway abstraction (DIP + OCP). Callers never touch a provider SDK directly.
 */
public interface PaymentGateway {

    PaymentProvider provider();

    CheckoutSession createCheckout(Booking booking, Quote quote, String successUrl, String cancelUrl);

    boolean verifyWebhookSignature(String payload, HttpHeaders headers);

    WebhookEvent parseWebhook(String payload);
}
