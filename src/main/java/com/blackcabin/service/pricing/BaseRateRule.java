package com.blackcabin.service.pricing;

import com.blackcabin.domain.entity.CabinSettings;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Fallback rule: the configured base nightly rate. Always applies. */
@Component
public class BaseRateRule implements PricingRule {

    @Override
    public int order() {
        return 1000;
    }

    @Override
    public Optional<BigDecimal> nightlyRate(LocalDate night, CabinSettings settings) {
        return Optional.of(settings.getBaseRate());
    }
}
