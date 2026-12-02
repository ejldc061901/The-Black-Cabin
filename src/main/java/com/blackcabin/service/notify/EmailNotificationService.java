package com.blackcabin.service.notify;

import com.blackcabin.config.AppProperties;
import com.blackcabin.domain.entity.Booking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Sends transactional email. Never logs guest email addresses, phone numbers, or payment
 * tokens; only the non-guessable booking reference is logged.
 */
@Service
public class EmailNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    private final JavaMailSender mailSender;
    private final AppProperties.Mail config;

    public EmailNotificationService(JavaMailSender mailSender, AppProperties properties) {
        this.mailSender = mailSender;
        this.config = properties.mail();
    }

    @Override
    @Async
    public void bookingConfirmed(Booking booking) {
        if (config == null || !config.enabled()) {
            log.info("Booking {} confirmed (email disabled)", booking.getRef());
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(config.from());
            message.setTo(booking.getEmail());
            message.setSubject("Your Black Cabin booking is confirmed - " + booking.getRef());
            message.setText("""
                    Hi %s,

                    Your stay at The Black Cabin is confirmed.

                    Reference: %s
                    Check-in:  %s
                    Check-out: %s
                    Guests:    %d
                    Total:     PHP %s

                    We will share the exact address closer to your arrival.

                    - The Black Cabin
                    """.formatted(
                    booking.getName(),
                    booking.getRef(),
                    booking.getCheckIn(),
                    booking.getCheckOut(),
                    booking.getGuests(),
                    booking.getTotal().toPlainString()));
            mailSender.send(message);
            log.info("Confirmation email sent for booking {}", booking.getRef());
        } catch (MailException e) {
            log.warn("Confirmation email failed for booking {}", booking.getRef());
        }
    }
}
