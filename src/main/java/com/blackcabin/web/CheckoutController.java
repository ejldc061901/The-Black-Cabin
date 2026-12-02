package com.blackcabin.web;

import com.blackcabin.domain.entity.Booking;
import com.blackcabin.domain.enums.PaymentProvider;
import com.blackcabin.service.BookingService;
import com.blackcabin.service.WebhookService;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Local-only test checkout. Disabled in production by {@code blackcabin.payments.fake.enabled}.
 */
@Controller
public class CheckoutController {

    private final BookingService bookingService;
    private final WebhookService webhookService;

    public CheckoutController(BookingService bookingService, WebhookService webhookService) {
        this.bookingService = bookingService;
        this.webhookService = webhookService;
    }

    @GetMapping("/checkout/fake/{ref}")
    public String show(@PathVariable String ref, Model model) {
        Booking booking = bookingService.byRef(ref);
        model.addAttribute("booking", booking);
        return "checkout/fake";
    }

    @PostMapping("/checkout/fake/{ref}")
    public String pay(@PathVariable String ref) {
        String payload = "{\"eventId\":\"fake-" + ref + "\",\"ref\":\"" + ref + "\",\"paid\":true}";
        webhookService.handle(PaymentProvider.FAKE, payload, new HttpHeaders());
        return "redirect:/success/" + ref;
    }
}
