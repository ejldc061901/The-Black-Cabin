package com.blackcabin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.blackcabin.domain.entity.CabinSettings;
import com.blackcabin.domain.value.Quote;
import com.blackcabin.service.pricing.BaseRateRule;
import com.blackcabin.service.pricing.PricingRule;
import com.blackcabin.service.pricing.WeekendRule;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class PricingServiceTest {

    private final CabinSettings settings = new CabinSettings(
            new BigDecimal("4500.00"),
            new BigDecimal("500.00"),
            new BigDecimal("10.00"),
            new BigDecimal("20.00"),
            "2:00 PM",
            "11:00 AM",
            3);

    private final PricingService pricing = new PricingService(
            mock(CabinSettingsService.class),
            List.of(new WeekendRule(), new BaseRateRule()));

    @Test
    void pricesWeeknightsAtBaseRate() {
        Quote quote = pricing.quote(settings, LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 10));

        assertThat(quote.nights()).isEqualTo(3);
        assertThat(quote.subtotal()).isEqualByComparingTo("13500.00");
        assertThat(quote.cleaning()).isEqualByComparingTo("500.00");
        assertThat(quote.service()).isEqualByComparingTo("1350.00");
        assertThat(quote.total()).isEqualByComparingTo("15350.00");
    }

    @Test
    void appliesWeekendSurchargeOnFridayAndSaturdayNights() {
        Quote quote = pricing.quote(settings, LocalDate.of(2026, 12, 11), LocalDate.of(2026, 12, 13));

        assertThat(quote.nights()).isEqualTo(2);
        assertThat(quote.subtotal()).isEqualByComparingTo("10800.00");
        assertThat(quote.service()).isEqualByComparingTo("1080.00");
        assertThat(quote.total()).isEqualByComparingTo("12380.00");
    }

    @Test
    void returnsEmptyQuoteForInvalidRange() {
        Quote quote = pricing.quote(settings, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 10));

        assertThat(quote.nights()).isZero();
        assertThat(quote.total()).isEqualByComparingTo("0.00");
    }

    @Test
    void ignoresWeekendRuleWhenSurchargeIsZero() {
        CabinSettings noSurcharge = new CabinSettings(
                new BigDecimal("4500.00"),
                new BigDecimal("500.00"),
                new BigDecimal("10.00"),
                BigDecimal.ZERO,
                "2:00 PM",
                "11:00 AM",
                3);
        PricingService plain = new PricingService(
                mock(CabinSettingsService.class),
                List.<PricingRule>of(new WeekendRule(), new BaseRateRule()));

        Quote quote = plain.quote(noSurcharge, LocalDate.of(2026, 12, 11), LocalDate.of(2026, 12, 13));

        assertThat(quote.subtotal()).isEqualByComparingTo("9000.00");
    }
}
