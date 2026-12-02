package com.blackcabin.service;

import com.blackcabin.domain.entity.BlockedDate;
import com.blackcabin.domain.entity.Booking;
import com.blackcabin.domain.entity.CabinSettings;
import com.blackcabin.domain.enums.BookingStatus;
import com.blackcabin.domain.value.Availability;
import com.blackcabin.repository.BlockedDateRepository;
import com.blackcabin.repository.BookingRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read-only availability queries (ISP): never mutates calendars.
 */
@Service
public class AvailabilityQueryService {

    private final BookingRepository bookingRepository;
    private final BlockedDateRepository blockedDateRepository;
    private final CabinSettingsService settingsService;
    private final Clock clock;

    public AvailabilityQueryService(BookingRepository bookingRepository,
                                    BlockedDateRepository blockedDateRepository,
                                    CabinSettingsService settingsService,
                                    Clock clock) {
        this.bookingRepository = bookingRepository;
        this.blockedDateRepository = blockedDateRepository;
        this.settingsService = settingsService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Availability check(LocalDate checkIn, LocalDate checkOut, int guests) {
        CabinSettings settings = settingsService.get();
        if (checkIn == null || checkOut == null) {
            return Availability.no("Choose your dates.");
        }
        if (checkIn.isBefore(LocalDate.now(clock))) {
            return Availability.no("Check-in cannot be in the past.");
        }
        if (!checkOut.isAfter(checkIn)) {
            return Availability.no("Check-out must be after check-in.");
        }
        if (guests < 1) {
            return Availability.no("At least one guest is required.");
        }
        if (guests > settings.getMaxGuests()) {
            return Availability.no("Maximum " + settings.getMaxGuests() + " guests.");
        }

        Set<LocalDate> taken = new HashSet<>();
        for (BlockedDate blocked : blockedDateRepository.findByDateBetween(checkIn, checkOut.minusDays(1))) {
            taken.add(blocked.getDate());
        }

        Instant now = clock.instant();
        List<Booking> active = new ArrayList<>();
        active.addAll(bookingRepository.findByStatusAndCheckInLessThanAndCheckOutGreaterThan(
                BookingStatus.CONFIRMED, checkOut, checkIn));
        active.addAll(bookingRepository.findByStatusAndCheckInLessThanAndCheckOutGreaterThan(
                BookingStatus.PENDING, checkOut, checkIn));
        for (Booking booking : active) {
            if (!booking.holdsDates(now)) {
                continue;
            }
            for (LocalDate night = booking.getCheckIn(); night.isBefore(booking.getCheckOut()); night = night.plusDays(1)) {
                taken.add(night);
            }
        }

        List<LocalDate> conflicts = new ArrayList<>();
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        for (int i = 0; i < nights; i++) {
            LocalDate night = checkIn.plusDays(i);
            if (taken.contains(night)) {
                conflicts.add(night);
            }
        }
        return conflicts.isEmpty() ? Availability.available() : Availability.conflicts(conflicts);
    }

    public boolean isAvailable(LocalDate checkIn, LocalDate checkOut, int guests) {
        return check(checkIn, checkOut, guests).ok();
    }
}
