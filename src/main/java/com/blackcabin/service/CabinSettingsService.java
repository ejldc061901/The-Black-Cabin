package com.blackcabin.service;

import com.blackcabin.domain.entity.CabinSettings;
import com.blackcabin.repository.CabinSettingsRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CabinSettingsService {

    private final CabinSettingsRepository repository;

    public CabinSettingsService(CabinSettingsRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CabinSettings get() {
        return repository.findById(CabinSettings.SINGLETON_ID)
                .orElseGet(() -> repository.save(defaults()));
    }

    @Transactional
    public CabinSettings update(BigDecimal baseRate, BigDecimal cleaningFee, BigDecimal serviceFeePct,
                                BigDecimal weekendSurchargePct, String checkInTime, String checkOutTime,
                                int maxGuests) {
        CabinSettings settings = get();
        settings.update(baseRate, cleaningFee, serviceFeePct,
                weekendSurchargePct == null ? BigDecimal.ZERO : weekendSurchargePct,
                checkInTime, checkOutTime, maxGuests);
        return repository.save(settings);
    }

    public static CabinSettings defaults() {
        return new CabinSettings(
                new BigDecimal("4500.00"),
                new BigDecimal("500.00"),
                new BigDecimal("10.00"),
                BigDecimal.ZERO.setScale(2),
                "2:00 PM",
                "11:00 AM",
                3);
    }

    public Instant lastUpdated() {
        return get().getUpdatedAt();
    }
}
