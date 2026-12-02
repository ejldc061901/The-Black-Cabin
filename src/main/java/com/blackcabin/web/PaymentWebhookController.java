package com.blackcabin.web;

import com.blackcabin.domain.enums.PaymentProvider;
import com.blackcabin.service.WebhookService;
import com.blackcabin.service.exception.BookingNotFoundException;
import com.blackcabin.service.payment.SignatureVerificationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks")
public class PaymentWebhookController {

    private final WebhookService webhookService;

    public PaymentWebhookController(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @PostMapping("/paymongo")
    public ResponseEntity<Void> paymongo(@RequestBody String payload,
                                         @RequestHeader HttpHeaders headers) {
        return handle(PaymentProvider.PAYMONGO, payload, headers);
    }

    @PostMapping("/stripe")
    public ResponseEntity<Void> stripe(@RequestBody String payload,
                                       @RequestHeader HttpHeaders headers) {
        return handle(PaymentProvider.STRIPE, payload, headers);
    }

    @PostMapping("/fake")
    public ResponseEntity<Void> fake(@RequestBody String payload,
                                     @RequestHeader HttpHeaders headers) {
        return handle(PaymentProvider.FAKE, payload, headers);
    }

    private ResponseEntity<Void> handle(PaymentProvider provider, String payload, HttpHeaders headers) {
        try {
            webhookService.handle(provider, payload, headers);
            return ResponseEntity.ok().build();
        } catch (SignatureVerificationException e) {
            return ResponseEntity.badRequest().build();
        } catch (BookingNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (RuntimeException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
