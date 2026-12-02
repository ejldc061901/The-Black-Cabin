package com.blackcabin.service;

import com.blackcabin.domain.ReferenceCode;
import com.blackcabin.domain.entity.Booking;
import com.blackcabin.domain.enums.BookingStatus;
import com.blackcabin.domain.value.Availability;
import com.blackcabin.domain.value.Quote;
import com.blackcabin.repository.BookingRepository;
import com.blackcabin.repository.CabinSettingsRepository;
import com.blackcabin.service.exception.BookingNotAvailableException;
import com.blackcabin.service.exception.BookingNotFoundException;
import com.blackcabin.service.exception.InvalidPaymentMethodException;
import com.blackcabin.service.notify.NotificationService;
import com.blackcabin.service.payment.CheckoutSession;
import com.blackcabin.service.payment.PaymentGateway;
import com.blackcabin.service.payment.PaymentGatewayRouter;
import com.blackcabin.service.payment.PaymentMethodCatalog;
import com.blackcabin.web.dto.BookingRequest;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final CabinSettingsRepository cabinSettingsRepository;
    private final CabinSettingsService settingsService;
    private final AvailabilityQueryService availabilityQueryService;
    private final PricingService pricingService;
    private final PaymentGatewayRouter paymentGatewayRouter;
    private final PaymentMethodCatalog paymentMethodCatalog;
    private final NotificationService notificationService;
    private final Clock clock;

    public BookingService(BookingRepository bookingRepository,
                          CabinSettingsRepository cabinSettingsRepository,
                          CabinSettingsService settingsService,
                          AvailabilityQueryService availabilityQueryService,
                          PricingService pricingService,
                          PaymentGatewayRouter paymentGatewayRouter,
                          PaymentMethodCatalog paymentMethodCatalog,
                          NotificationService notificationService,
                          Clock clock) {
        this.bookingRepository = bookingRepository;
        this.cabinSettingsRepository = cabinSettingsRepository;
        this.settingsService = settingsService;
        this.availabilityQueryService = availabilityQueryService;
        this.pricingService = pricingService;
        this.paymentGatewayRouter = paymentGatewayRouter;
        this.paymentMethodCatalog = paymentMethodCatalog;
        this.notificationService = notificationService;
        this.clock = clock;
    }

    public record BookingResult(Booking booking, String checkoutUrl, Quote quote) {
    }

    @Transactional
    public BookingResult create(BookingRequest request, String baseUrl) {
        if (!paymentMethodCatalog.isAvailable(request.getPaymentProvider())) {
            throw new InvalidPaymentMethodException("That payment method is not available.");
        }
        // Serialize booking creation so two guests cannot hold the same nights concurrently.
        settingsService.get();
        cabinSettingsRepository.findByIdForUpdate(com.blackcabin.domain.entity.CabinSettings.SINGLETON_ID);

        Availability availability = availabilityQueryService.check(
                request.getCheckIn(), request.getCheckOut(), request.getGuests());
        if (!availability.ok()) {
            throw new BookingNotAvailableException(availability.reason());
        }

        Quote quote = pricingService.quote(request.getCheckIn(), request.getCheckOut());
        String ref = uniqueReference();
        Booking booking = new Booking(
                ref,
                request.getName().trim(),
                request.getPhone().trim(),
                request.getEmail().trim(),
                request.getNotes() == null ? null : request.getNotes().trim(),
                request.getCheckIn(),
                request.getCheckOut(),
                request.getGuests(),
                quote.nights(),
                quote.total(),
                request.getPaymentProvider());
        booking = bookingRepository.save(booking);

        PaymentGateway gateway = paymentGatewayRouter.get(request.getPaymentProvider());
        CheckoutSession session = gateway.createCheckout(
                booking,
                quote,
                baseUrl + "/success/" + ref,
                baseUrl + "/book?cancelled=" + ref);
        booking.setExternalCheckoutId(session.externalId());
        bookingRepository.save(booking);
        log.info("Created pending booking {}", ref);
        return new BookingResult(booking, session.url(), quote);
    }

    @Transactional(readOnly = true)
    public Booking byRef(String ref) {
        return bookingRepository.findByRef(ref)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found."));
    }

    @Transactional(readOnly = true)
    public List<Booking> all() {
        return bookingRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Booking> confirmed() {
        return bookingRepository.findByStatusOrderByCheckInAsc(BookingStatus.CONFIRMED);
    }

    @Transactional
    public void cancel(UUID id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found."));
        booking.cancel();
        bookingRepository.save(booking);
    }

    /**
     * Status transition used by the webhook flow. Must run inside the caller's transaction so
     * the idempotency record and the confirmation commit atomically.
     */
    public void confirm(Booking booking) {
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            return;
        }
        if (booking.getStatus() == BookingStatus.CANCELLED || booking.getStatus() == BookingStatus.EXPIRED) {
            throw new BookingNotAvailableException("Booking is no longer active.");
        }
        booking.markConfirmed();
        bookingRepository.save(booking);
        notifyAfterCommit(booking);
        log.info("Booking {} confirmed", booking.getRef());
    }

    private void notifyAfterCommit(Booking booking) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    notificationService.bookingConfirmed(booking);
                }
            });
        } else {
            notificationService.bookingConfirmed(booking);
        }
    }

    @Transactional
    public int expireStaleHolds() {
        Instant now = clock.instant();
        int expired = 0;
        for (Booking booking : bookingRepository.findByStatusOrderByCheckInAsc(BookingStatus.PENDING)) {
            if (booking.getHoldExpiresAt() != null && booking.getHoldExpiresAt().isBefore(now)) {
                booking.expire();
                bookingRepository.save(booking);
                expired++;
            }
        }
        return expired;
    }

    @Scheduled(fixedDelay = 300_000)
    public void scheduledHoldCleanup() {
        try {
            int expired = expireStaleHolds();
            if (expired > 0) {
                log.info("Expired {} stale booking holds", expired);
            }
        } catch (RuntimeException e) {
            log.warn("Stale hold cleanup failed");
        }
    }

    private String uniqueReference() {
        for (int attempt = 0; attempt < 10; attempt++) {
            String ref = ReferenceCode.generate();
            if (!bookingRepository.existsByRef(ref)) {
                return ref;
            }
        }
        throw new IllegalStateException("Could not allocate a booking reference.");
    }
}
