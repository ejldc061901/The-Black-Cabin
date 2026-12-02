package com.blackcabin.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ReferenceCodeTest {

    @Test
    void generatesReadableNonSequentialReferences() {
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            String ref = ReferenceCode.generate();
            assertThat(ref).matches("BC-[A-HJ-NP-Z2-9]{8}");
            assertThat(seen.add(ref)).isTrue();
        }
    }
}
