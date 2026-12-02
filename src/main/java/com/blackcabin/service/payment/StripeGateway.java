package com.blackcabin.service.payment;

import com.blackcabin.config.AppProperties;
import com.blackcabin.domain.entity.Booking;
import com.blackcabin.domain.enums.PaymentProvider;
import com.blackcabin.domain.value.Quote;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class StripeGateway implements PaymentGateway {

    private static final String SIGNATURE_HEADER = "Stripe-Signature";

    private final AppProperties.Payments.Stripe config;
    private final ObjectMapper mapper;
    private final RestClient client;

    public StripeGateway(AppProperties properties, ObjectMapper mapper) {
        this.config = properties.payments().stripe();
        this.mapper = mapper;
        String baseUrl = config.baseUrl() == null ? "https://api.stripe.com" : config.baseUrl();
        this.client = RestClient.builder().baseUrl(baseUrl).build();
    }

    @Override
    public PaymentProvider provider() {
        return PaymentProvider.STRIPE;
    }

    @Override
    public CheckoutSession createCheckout(Booking booking, Quote quote, String successUrl, String cancelUrl) {
        requireKey();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("mode", "payment");
        form.add("success_url", successUrl);
        form.add("cancel_url", cancelUrl);
        form.add("client_reference_id", booking.getRef());
        form.add("line_items[0][quantity]", "1");
        form.add("line_items[0][price_data][currency]", "php");
        form.add("line_items[0][price_data][unit_amount]", centavos(quote.total()));
        form.add("line_items[0][price_data][product_data][name]",
                "The Black Cabin stay (" + booking.getNights() + " nights)");
        try {
            String body = client.post()
                    .uri("/v1/checkout/sessions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + config.secretKey())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(String.class);
            JsonNode response = mapper.readTree(body);
            String id = response.path("id").asText(null);
            String url = response.path("url").asText(null);
            if (id == null || url == null) {
                throw new PaymentProcessingException("Stripe did not return a checkout session");
            }
            return new CheckoutSession(url, id);
        } catch (RestClientException e) {
            throw new PaymentProcessingException("Stripe checkout could not be created", e);
        } catch (Exception e) {
            throw new PaymentProcessingException("Stripe checkout could not be created", e);
        }
    }

    @Override
    public boolean verifyWebhookSignature(String payload, HttpHeaders headers) {
        String secret = config.webhookSecret();
        String header = headers.getFirst(SIGNATURE_HEADER);
        if (secret == null || secret.isBlank() || header == null || header.isBlank()) {
            return false;
        }
        String timestamp = null;
        List<String> signatures = new ArrayList<>();
        for (String part : header.split(",")) {
            int idx = part.indexOf('=');
            if (idx < 0) {
                continue;
            }
            String key = part.substring(0, idx).trim();
            String value = part.substring(idx + 1).trim();
            if ("t".equals(key)) {
                timestamp = value;
            } else if ("v1".equals(key)) {
                signatures.add(value);
            }
        }
        if (timestamp == null || signatures.isEmpty()) {
            return false;
        }
        String expected = Hmac.signHex(secret, timestamp + "." + payload);
        return signatures.stream().anyMatch(signature -> Hmac.constantTimeEquals(expected, signature));
    }

    @Override
    public WebhookEvent parseWebhook(String payload) {
        try {
            JsonNode root = mapper.readTree(payload);
            String eventId = root.path("id").asText(null);
            String type = root.path("type").asText("");
            JsonNode object = root.path("data").path("object");
            String reference = object.path("client_reference_id").asText(null);
            String paymentStatus = object.path("payment_status").asText("");
            boolean completed = "checkout.session.completed".equals(type)
                    || "checkout.session.async_payment_succeeded".equals(type);
            boolean paid = completed && "paid".equalsIgnoreCase(paymentStatus);
            if (eventId == null || reference == null) {
                throw new PaymentProcessingException("Stripe webhook missing event id or reference");
            }
            return new WebhookEvent(eventId, reference, paid);
        } catch (PaymentProcessingException e) {
            throw e;
        } catch (Exception e) {
            throw new PaymentProcessingException("Stripe webhook could not be parsed", e);
        }
    }

    private static String centavos(BigDecimal total) {
        return total.multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP)
                .toPlainString();
    }

    private void requireKey() {
        if (config.secretKey() == null || config.secretKey().isBlank()) {
            throw new PaymentProcessingException("Stripe is not configured");
        }
    }
}
