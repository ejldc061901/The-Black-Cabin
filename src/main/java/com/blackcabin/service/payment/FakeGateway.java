package com.blackcabin.service.payment;

import com.blackcabin.config.AppProperties;
import com.blackcabin.domain.entity.Booking;
import com.blackcabin.domain.enums.PaymentProvider;
import com.blackcabin.domain.value.Quote;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

/**
 * Local-only gateway. It never contacts a payment provider and is disabled in production
 * by configuration.
 */
@Component
public class FakeGateway implements PaymentGateway {

    private final AppProperties properties;
    private final ObjectMapper mapper;

    public FakeGateway(AppProperties properties, ObjectMapper mapper) {
        this.properties = properties;
        this.mapper = mapper;
    }

    @Override
    public PaymentProvider provider() {
        return PaymentProvider.FAKE;
    }

    private boolean enabled() {
        return properties.payments() != null
                && properties.payments().fake() != null
                && properties.payments().fake().enabled();
    }

    @Override
    public CheckoutSession createCheckout(Booking booking, Quote quote, String successUrl, String cancelUrl) {
        if (!enabled()) {
            throw new PaymentProcessingException("Test payments are disabled");
        }
        return new CheckoutSession(properties.baseUrl() + "/checkout/fake/" + booking.getRef(),
                "fake_" + booking.getRef());
    }

    @Override
    public boolean verifyWebhookSignature(String payload, HttpHeaders headers) {
        return enabled();
    }

    @Override
    public WebhookEvent parseWebhook(String payload) {
        try {
            JsonNode root = mapper.readTree(payload);
            String eventId = root.path("eventId").asText(null);
            String ref = root.path("ref").asText(null);
            boolean paid = root.path("paid").asBoolean(false);
            if (eventId == null || ref == null) {
                throw new PaymentProcessingException("Test webhook missing eventId or ref");
            }
            return new WebhookEvent(eventId, ref, paid);
        } catch (PaymentProcessingException e) {
            throw e;
        } catch (Exception e) {
            throw new PaymentProcessingException("Test webhook could not be parsed", e);
        }
    }
}
