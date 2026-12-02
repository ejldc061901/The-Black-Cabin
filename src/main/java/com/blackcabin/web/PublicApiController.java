package com.blackcabin.web;

import com.blackcabin.domain.entity.Booking;
import com.blackcabin.domain.value.Availability;
import com.blackcabin.domain.value.Quote;
import com.blackcabin.service.AvailabilityQueryService;
import com.blackcabin.service.BookingService;
import com.blackcabin.service.PricingService;
import com.blackcabin.web.dto.QuoteResponse;
import java.time.LocalDate;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicApiController {

    private final PricingService pricingService;
    private final AvailabilityQueryService availabilityQueryService;
    private final BookingService bookingService;

    public PublicApiController(PricingService pricingService,
                               AvailabilityQueryService availabilityQueryService,
                               BookingService bookingService) {
        this.pricingService = pricingService;
        this.availabilityQueryService = availabilityQueryService;
        this.bookingService = bookingService;
    }

    @GetMapping("/quote")
    public QuoteResponse quote(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @RequestParam(defaultValue = "1") int guests) {
        Quote quote = pricingService.quote(checkIn, checkOut);
        Availability availability = availabilityQueryService.check(checkIn, checkOut, guests);
        return QuoteResponse.of(quote, availability.ok(), availability.reason());
    }

    @GetMapping("/api/bookings/{ref}/status")
    public Map<String, String> status(@PathVariable String ref) {
        Booking booking = bookingService.byRef(ref);
        return Map.of("ref", booking.getRef(), "status", booking.getStatus().name());
    }
}
