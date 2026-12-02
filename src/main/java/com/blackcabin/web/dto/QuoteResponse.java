package com.blackcabin.web.dto;

import com.blackcabin.domain.value.Quote;
import java.math.BigDecimal;

public record QuoteResponse(int nights, BigDecimal subtotal, BigDecimal cleaning,
                            BigDecimal service, BigDecimal total, boolean available, String reason) {

    public static QuoteResponse of(Quote quote, boolean available, String reason) {
        return new QuoteResponse(quote.nights(), quote.subtotal(), quote.cleaning(),
                quote.service(), quote.total(), available, reason);
    }
}
