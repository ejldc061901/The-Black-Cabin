package com.blackcabin.service.payment;

import com.blackcabin.domain.enums.PaymentProvider;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class PaymentGatewayRouter {

    private final Map<PaymentProvider, PaymentGateway> gateways = new EnumMap<>(PaymentProvider.class);

    public PaymentGatewayRouter(List<PaymentGateway> gateways) {
        for (PaymentGateway gateway : gateways) {
            this.gateways.put(gateway.provider(), gateway);
        }
    }

    public PaymentGateway get(PaymentProvider provider) {
        PaymentGateway gateway = gateways.get(provider);
        if (gateway == null) {
            throw new PaymentProcessingException("Unsupported payment provider: " + provider);
        }
        return gateway;
    }
}
