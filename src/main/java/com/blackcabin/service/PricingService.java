package com.blackcabin.service;

import com.blackcabin.domain.entity.CabinSettings;
import com.blackcabin.domain.value.Quote;
import com.blackcabin.service.pricing.PricingRule;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Server-side single source of truth for money. Mirrors the legacy client rule but is the
 * only place a booking total is ever calculated.
 */
@Service
public class PricingService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final CabinSettingsService settingsService;
    private final List<PricingRule> rules;

    public PricingService(CabinSettingsService settingsService, List<PricingRule> rules) {
        this.settingsService = settingsService;
        this.rules = rules.stream().sorted(Comparator.comparingInt(PricingRule::order)).toList();
    }

    public Quote quote(LocalDate checkIn, LocalDate checkOut) {
        return quote(settingsService.get(), checkIn, checkOut);
    }

    public Quote quote(CabinSettings settings, LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            return Quote.empty();
        }
        int nights = (int) Math.max(0, ChronoUnit.DAYS.between(checkIn, checkOut));
        if (nights == 0) {
            return Quote.empty();
        }
        BigDecimal subtotal = BigDecimal.ZERO;
        for (int i = 0; i < nights; i++) {
            subtotal = subtotal.add(nightlyRate(checkIn.plusDays(i), settings));
        }
        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal service = subtotal.multiply(settings.getServiceFeePct())
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
        BigDecimal cleaning = settings.getCleaningFee().setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(cleaning).add(service).setScale(2, RoundingMode.HALF_UP);
        return new Quote(nights, subtotal, cleaning, service, total);
    }

    private BigDecimal nightlyRate(LocalDate night, CabinSettings settings) {
        for (PricingRule rule : rules) {
            Optional<BigDecimal> rate = rule.nightlyRate(night, settings);
            if (rate.isPresent()) {
                return rate.get();
            }
        }
        return settings.getBaseRate();
    }
}
