package com.blackcabin.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Strongly typed application configuration. Secrets are bound from environment variables
 * and are never logged.
 */
@ConfigurationProperties(prefix = "blackcabin")
public record AppProperties(
        String baseUrl,
        boolean seedDemoData,
        Admin admin,
        RateLimit rateLimit,
        Security security,
        Payments payments,
        Pricing pricing,
        Storage storage,
        Mail mail,
        Ical ical
) {
    public record Admin(String username, String password) {
    }

    public record RateLimit(boolean enabled, int capacity, int refillMinutes) {
    }

    public record Security(boolean secureCookies, boolean hsts) {
    }

    public record Payments(PayMongo paymongo, Stripe stripe, Fake fake) {
        public record PayMongo(String secretKey, String webhookSecret, String baseUrl) {
        }

        public record Stripe(String secretKey, String webhookSecret, String baseUrl) {
        }

        public record Fake(boolean enabled) {
        }
    }

    public record Pricing(String holidayDates, java.math.BigDecimal holidaySurchargePct) {
    }

    public record Storage(String provider, String supabaseUrl, String supabaseServiceKey,
                          String bucket, String localDir) {
    }

    public record Mail(String from, boolean enabled) {
    }

    public record Ical(String feeds) {
    }
}
