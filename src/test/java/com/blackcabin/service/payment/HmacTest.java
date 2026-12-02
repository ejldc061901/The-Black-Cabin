package com.blackcabin.service.payment;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class HmacTest {

    @Test
    void signsWithHmacSha256() {
        String signature = Hmac.signHex("key", "The quick brown fox jumps over the lazy dog");
        assertThat(signature)
                .isEqualTo("f7bc83f430538424b13298e6aa6fb143ef4d59a14946175997479dbc2d1a3cd8");
    }

    @Test
    void comparesInConstantTimeSafely() {
        assertThat(Hmac.constantTimeEquals("abc", "abc")).isTrue();
        assertThat(Hmac.constantTimeEquals("abc", "abd")).isFalse();
        assertThat(Hmac.constantTimeEquals(null, "abc")).isFalse();
        assertThat(Hmac.constantTimeEquals("abc", null)).isFalse();
    }
}
