package com.blackcabin.web;

import com.blackcabin.config.AppProperties;
import com.blackcabin.domain.entity.Booking;
import com.blackcabin.domain.value.Availability;
import com.blackcabin.domain.value.Quote;
import com.blackcabin.service.AvailabilityQueryService;
import com.blackcabin.service.BookingService;
import com.blackcabin.service.CabinSettingsService;
import com.blackcabin.service.PricingService;
import com.blackcabin.service.exception.BookingNotAvailableException;
import com.blackcabin.service.exception.InvalidPaymentMethodException;
import com.blackcabin.service.payment.PaymentMethodCatalog;
import com.blackcabin.service.payment.PaymentProcessingException;
import com.blackcabin.web.dto.BookingRequest;
import jakarta.validation.Valid;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class BookingController {

    private final BookingService bookingService;
    private final PricingService pricingService;
    private final AvailabilityQueryService availabilityQueryService;
    private final PaymentMethodCatalog paymentMethodCatalog;
    private final CabinSettingsService settingsService;
    private final AppProperties properties;
    private final Clock clock;

    public BookingController(BookingService bookingService,
                             PricingService pricingService,
                             AvailabilityQueryService availabilityQueryService,
                             PaymentMethodCatalog paymentMethodCatalog,
                             CabinSettingsService settingsService,
                             AppProperties properties,
                             Clock clock) {
        this.bookingService = bookingService;
        this.pricingService = pricingService;
        this.availabilityQueryService = availabilityQueryService;
        this.paymentMethodCatalog = paymentMethodCatalog;
        this.settingsService = settingsService;
        this.properties = properties;
        this.clock = clock;
    }

    @GetMapping("/book")
    public String book(Model model) {
        BookingRequest form = new BookingRequest();
        form.setCheckIn(LocalDate.now(clock).plusDays(7));
        form.setCheckOut(LocalDate.now(clock).plusDays(9));
        form.setGuests(Math.min(2, settingsService.get().getMaxGuests()));
        List<PaymentMethodCatalog.PaymentMethod> methods = paymentMethodCatalog.available();
        if (!methods.isEmpty()) {
            form.setPaymentProvider(methods.get(0).provider());
        }
        model.addAttribute("form", form);
        populate(model, form);
        return "book";
    }

    @PostMapping("/book")
    public String submit(@Valid @ModelAttribute("form") BookingRequest form,
                         BindingResult binding,
                         Model model) {
        if (binding.hasErrors()) {
            populate(model, form);
            return "book";
        }
        try {
            BookingService.BookingResult result = bookingService.create(form, properties.baseUrl());
            return "redirect:" + result.checkoutUrl();
        } catch (BookingNotAvailableException | InvalidPaymentMethodException | PaymentProcessingException e) {
            binding.reject("booking", e.getMessage());
            populate(model, form);
            return "book";
        }
    }

    @GetMapping("/success/{ref}")
    public String success(@PathVariable String ref, Model model) {
        Booking booking = bookingService.byRef(ref);
        model.addAttribute("booking", booking);
        return "success";
    }

    private void populate(Model model, BookingRequest form) {
        model.addAttribute("paymentMethods", paymentMethodCatalog.available());
        model.addAttribute("today", LocalDate.now(clock));
        model.addAttribute("maxGuests", settingsService.get().getMaxGuests());
        if (form.getCheckIn() != null && form.getCheckOut() != null) {
            Quote quote = pricingService.quote(form.getCheckIn(), form.getCheckOut());
            Availability availability = availabilityQueryService.check(
                    form.getCheckIn(), form.getCheckOut(), form.getGuests());
            model.addAttribute("quote", quote);
            model.addAttribute("availability", availability);
        }
    }
}
