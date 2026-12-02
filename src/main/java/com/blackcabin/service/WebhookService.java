package com.blackcabin.service;

import com.blackcabin.domain.entity.Booking;
import com.blackcabin.domain.entity.ProcessedWebhookEvent;
import com.blackcabin.domain.enums.PaymentProvider;
import com.blackcabin.repository.BookingRepository;
import com.blackcabin.repository.ProcessedWebhookEventRepository;
import com.blackcabin.service.exception.BookingNotFoundException;
import com.blackcabin.service.payment.PaymentGateway;
import com.blackcabin.service.payment.PaymentGatewayRouter;
import com.blackcabin.service.payment.SignatureVerificationException;
import com.blackcabin.service.payment.WebhookEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WebhookService {

    private static final Logger log = LoggerFactory.getLogger(WebhookService.class);

    public enum Outcome {
        PROCESSED,
        DUPLICATE
    }

    private final PaymentGatewayRouter router;
    private final ProcessedWebhookEventRepository processedRepository;
    private final BookingRepository bookingRepository;
    private final BookingService bookingService;

    public WebhookService(PaymentGatewayRouter router,
                          ProcessedWebhookEventRepository processedRepository,
                          BookingRepository bookingRepository,
                          BookingService bookingService) {
        this.router = router;
        this.processedRepository = processedRepository;
        this.bookingRepository = bookingRepository;
        this.bookingService = bookingService;
    }

    /**
     * Verifies the provider signature, enforces idempotency, and confirms the booking only when
     * the provider reports a successful payment. The whole operation is one transaction; the
     * pessimistic lock on the booking serializes concurrent retries.
     */
    @Transactional
    public Outcome handle(PaymentProvider provider, String payload, HttpHeaders headers) {
        PaymentGateway gateway = router.get(provider);
        if (!gateway.verifyWebhookSignature(payload, headers)) {
            throw new SignatureVerificationException("Invalid webhook signature");
        }
        WebhookEvent event = gateway.parseWebhook(payload);
        if (processedRepository.existsByProviderAndEventId(provider.name(), event.eventId())) {
            return Outcome.DUPLICATE;
        }
        Booking booking = bookingRepository.findByRefForUpdate(event.bookingRef())
                .orElseThrow(() -> new BookingNotFoundException("Unknown booking reference"));
        if (processedRepository.existsByProviderAndEventId(provider.name(), event.eventId())) {
            return Outcome.DUPLICATE;
        }
        processedRepository.save(new ProcessedWebhookEvent(provider.name(), event.eventId()));
        if (event.paid()) {
            bookingService.confirm(booking);
        }
        log.info("Processed {} webhook for booking {}", provider, event.bookingRef());
        return Outcome.PROCESSED;
    }
}
