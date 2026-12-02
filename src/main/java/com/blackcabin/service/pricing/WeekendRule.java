package com.blackcabin.service.pricing;

import com.blackcabin.domain.entity.CabinSettings;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Applies an optional weekend surcharge (Friday, Saturday, Sunday nights). */
@Component
public class WeekendRule implements PricingRule {

    @Override
    public int order() {
        return 100;
    }

    @Override
    public Optional<BigDecimal> nightlyRate(LocalDate night, CabinSettings settings) {
        BigDecimal pct = settings.getWeekendSurchargePct();
        if (pct == null || pct.signum() <= 0) {
            return Optional.empty();
        }
        DayOfWeek day = night.getDayOfWeek();
        if (day != DayOfWeek.FRIDAY && day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) {
            return Optional.empty();
        }
        BigDecimal multiplier = BigDecimal.ONE.add(pct.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
        return Optional.of(settings.getBaseRate().multiply(multiplier).setScale(2, RoundingMode.HALF_UP));
    }
}
