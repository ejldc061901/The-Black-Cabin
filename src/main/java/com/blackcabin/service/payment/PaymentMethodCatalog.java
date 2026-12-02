package com.blackcabin.service.payment;

import com.blackcabin.config.AppProperties;
import com.blackcabin.domain.enums.PaymentProvider;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PaymentMethodCatalog {

    public record PaymentMethod(PaymentProvider provider, String label, String description, String group) {
    }

    private final AppProperties properties;

    public PaymentMethodCatalog(AppProperties properties) {
        this.properties = properties;
    }

    public List<PaymentMethod> available() {
        List<PaymentMethod> methods = new ArrayList<>();
        AppProperties.Payments payments = properties.payments();
        if (payments != null && payments.fake() != null && payments.fake().enabled()) {
            methods.add(new PaymentMethod(PaymentProvider.FAKE, "Test payment",
                    "Local development only - no money moves", "TEST"));
        }
        if (payments != null && payments.paymongo() != null && hasText(payments.paymongo().secretKey())) {
            methods.add(new PaymentMethod(PaymentProvider.PAYMONGO, "GCash / Maya / Card",
                    "Philippine wallets and local cards via PayMongo", "PH"));
        }
        if (payments != null && payments.stripe() != null && hasText(payments.stripe().secretKey())) {
            methods.add(new PaymentMethod(PaymentProvider.STRIPE, "International card",
                    "Visa / Mastercard via Stripe", "INTL"));
        }
        return methods;
    }

    public boolean isAvailable(PaymentProvider provider) {
        return available().stream().anyMatch(m -> m.provider() == provider);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
