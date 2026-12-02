package com.blackcabin.domain.value;

import java.math.BigDecimal;

public record Quote(int nights, BigDecimal subtotal, BigDecimal cleaning, BigDecimal service, BigDecimal total) {

    public static Quote empty() {
        BigDecimal zero = BigDecimal.ZERO.setScale(2);
        return new Quote(0, zero, zero, zero, zero);
    }
}
