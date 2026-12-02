package com.blackcabin.service.pricing;

import com.blackcabin.config.AppProperties;
import com.blackcabin.domain.entity.CabinSettings;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;

/** Applies a configured surcharge on explicitly listed holiday dates. */
@Component
public class HolidayRule implements PricingRule {

    private final Set<LocalDate> holidays;
    private final BigDecimal surchargePct;

    public HolidayRule(AppProperties properties) {
        this.holidays = parse(properties.pricing() == null ? null : properties.pricing().holidayDates());
        BigDecimal pct = properties.pricing() == null ? null : properties.pricing().holidaySurchargePct();
        this.surchargePct = pct == null ? BigDecimal.ZERO : pct;
    }

    private static Set<LocalDate> parse(String csv) {
        Set<LocalDate> dates = new HashSet<>();
        if (csv == null || csv.isBlank()) {
            return dates;
        }
        for (String token : csv.split(",")) {
            String value = token.trim();
            if (value.isEmpty()) {
                continue;
            }
            try {
                dates.add(LocalDate.parse(value));
            } catch (RuntimeException ignored) {
                // Ignore malformed configuration entries rather than failing startup.
            }
        }
        return dates;
    }

    @Override
    public int order() {
        return 50;
    }

    @Override
    public Optional<BigDecimal> nightlyRate(LocalDate night, CabinSettings settings) {
        if (surchargePct.signum() <= 0 || !holidays.contains(night)) {
            return Optional.empty();
        }
        BigDecimal multiplier = BigDecimal.ONE.add(surchargePct.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
        return Optional.of(settings.getBaseRate().multiply(multiplier).setScale(2, RoundingMode.HALF_UP));
    }
}
