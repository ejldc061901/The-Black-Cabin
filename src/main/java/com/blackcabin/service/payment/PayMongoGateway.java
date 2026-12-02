package com.blackcabin.service.payment;

import com.blackcabin.config.AppProperties;
import com.blackcabin.domain.entity.Booking;
import com.blackcabin.domain.enums.PaymentProvider;
import com.blackcabin.domain.value.Quote;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Iterator;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class PayMongoGateway implements PaymentGateway {

    private static final String SIGNATURE_HEADER = "Paymongo-Signature";

    private final AppProperties.Payments.PayMongo config;
    private final ObjectMapper mapper;
    private final RestClient client;

    public PayMongoGateway(AppProperties properties, ObjectMapper mapper) {
        this.config = properties.payments().paymongo();
        this.mapper = mapper;
        String baseUrl = config.baseUrl() == null ? "https://api.paymongo.com" : config.baseUrl();
        this.client = RestClient.builder().baseUrl(baseUrl).build();
    }

    @Override
    public PaymentProvider provider() {
        return PaymentProvider.PAYMONGO;
    }

    @Override
    public CheckoutSession createCheckout(Booking booking, Quote quote, String successUrl, String cancelUrl) {
        requireKey();
        ObjectNode root = mapper.createObjectNode();
        ObjectNode attributes = root.putObject("data").putObject("attributes");
        attributes.put("send_email_receipt", false);
        attributes.put("show_description", true);
        attributes.put("description", "The Black Cabin - " + booking.getRef());
        attributes.put("reference_number", booking.getRef());
        attributes.put("success_url", successUrl);
        attributes.put("cancel_url", cancelUrl);

        ArrayNode methods = attributes.putArray("payment_method_types");
        methods.add("gcash");
        methods.add("maya");
        methods.add("card");

        ObjectNode item = attributes.putArray("line_items").addObject();
        item.put("currency", "PHP");
        item.put("amount", quote.total().multiply(java.math.BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP).intValueExact());
        item.put("name", "The Black Cabin stay (" + booking.getNights() + " nights)");
        item.put("quantity", 1);
        item.put("description", booking.getCheckIn() + " to " + booking.getCheckOut());

        String credentials = Base64.getEncoder()
                .encodeToString((config.secretKey() + ":").getBytes(StandardCharsets.UTF_8));
        try {
            String body = client.post()
                    .uri("/v1/checkout_sessions")
                    .header(HttpHeaders.AUTHORIZATION, "Basic " + credentials)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(root.toString())
                    .retrieve()
                    .body(String.class);
            JsonNode response = mapper.readTree(body);
            String id = response.path("data").path("id").asText(null);
            String url = response.path("data").path("attributes").path("checkout_url").asText(null);
            if (id == null || url == null) {
                throw new PaymentProcessingException("PayMongo did not return a checkout session");
            }
            return new CheckoutSession(url, id);
        } catch (RestClientException e) {
            throw new PaymentProcessingException("PayMongo checkout could not be created", e);
        } catch (Exception e) {
            throw new PaymentProcessingException("PayMongo checkout could not be created", e);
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
        String testSignature = null;
        String liveSignature = null;
        for (String part : header.split(",")) {
            int idx = part.indexOf('=');
            if (idx < 0) {
                continue;
            }
            String key = part.substring(0, idx).trim();
            String value = part.substring(idx + 1).trim();
            switch (key) {
                case "t" -> timestamp = value;
                case "te" -> testSignature = value;
                case "li" -> liveSignature = value;
                default -> {
                }
            }
        }
        if (timestamp == null) {
            return false;
        }
        String expected = Hmac.signHex(secret, timestamp + "." + payload);
        return Hmac.constantTimeEquals(expected, testSignature)
                || Hmac.constantTimeEquals(expected, liveSignature);
    }

    @Override
    public WebhookEvent parseWebhook(String payload) {
        try {
            JsonNode root = mapper.readTree(payload);
            String eventId = root.path("data").path("id").asText(null);
            String type = root.path("data").path("attributes").path("type").asText("");
            String reference = findText(root, "reference_number");
            String status = findText(root, "status");
            boolean paid = type.contains("paid")
                    || "paid".equalsIgnoreCase(status)
                    || "succeeded".equalsIgnoreCase(status);
            if (eventId == null || reference == null) {
                throw new PaymentProcessingException("PayMongo webhook missing event id or reference");
            }
            return new WebhookEvent(eventId, reference, paid);
        } catch (PaymentProcessingException e) {
            throw e;
        } catch (Exception e) {
            throw new PaymentProcessingException("PayMongo webhook could not be parsed", e);
        }
    }

    private static String findText(JsonNode node, String field) {
        if (node == null) {
            return null;
        }
        if (node.isObject()) {
            JsonNode direct = node.get(field);
            if (direct != null && direct.isValueNode()) {
                return direct.asText();
            }
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                String found = findText(fields.next().getValue(), field);
                if (found != null) {
                    return found;
                }
            }
        } else if (node.isArray()) {
            for (JsonNode child : node) {
                String found = findText(child, field);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private void requireKey() {
        if (config.secretKey() == null || config.secretKey().isBlank()) {
            throw new PaymentProcessingException("PayMongo is not configured");
        }
    }
}
