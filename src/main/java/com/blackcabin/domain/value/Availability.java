package com.blackcabin.domain.value;

import java.time.LocalDate;
import java.util.List;

public record Availability(boolean ok, String reason, List<LocalDate> conflicts) {

    public static Availability available() {
        return new Availability(true, null, List.of());
    }

    public static Availability no(String reason) {
        return new Availability(false, reason, List.of());
    }

    public static Availability conflicts(List<LocalDate> conflicts) {
        return new Availability(false, "Some nights are already taken.", List.copyOf(conflicts));
    }
}
