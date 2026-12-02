package com.blackcabin.service.pricing;

import com.blackcabin.domain.entity.CabinSettings;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Open/Closed pricing extension point. New pricing behaviour is added by implementing this
 * interface and registering it as a Spring bean; {@code PricingService} needs no changes.
 */
public interface PricingRule {

    int order();

    Optional<BigDecimal> nightlyRate(LocalDate night, CabinSettings settings);
}
