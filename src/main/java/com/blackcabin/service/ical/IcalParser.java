package com.blackcabin.service.ical;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Minimal, dependency-free RFC 5545 reader for the subset needed by availability sync:
 * unfolded lines, VEVENT blocks, and DTSTART/DTEND (date or date-time).
 */
@Component
public class IcalParser {

    public record DateRange(LocalDate start, LocalDate end) {
    }

    private static final DateTimeFormatter BASIC = DateTimeFormatter.BASIC_ISO_DATE;

    public List<DateRange> parse(String ics) {
        List<DateRange> ranges = new ArrayList<>();
        if (ics == null || ics.isBlank()) {
            return ranges;
        }
        List<String> lines = unfold(ics);
        boolean inEvent = false;
        LocalDate start = null;
        LocalDate end = null;
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.equalsIgnoreCase("BEGIN:VEVENT")) {
                inEvent = true;
                start = null;
                end = null;
            } else if (trimmed.equalsIgnoreCase("END:VEVENT")) {
                if (inEvent && start != null) {
                    LocalDate effectiveEnd = end == null ? start.plusDays(1) : end;
                    if (effectiveEnd.isAfter(start)) {
                        ranges.add(new DateRange(start, effectiveEnd));
                    }
                }
                inEvent = false;
            } else if (inEvent && trimmed.regionMatches(true, 0, "DTSTART", 0, 7)) {
                start = extractDate(trimmed);
            } else if (inEvent && trimmed.regionMatches(true, 0, "DTEND", 0, 5)) {
                end = extractDate(trimmed);
            }
        }
        return ranges;
    }

    private static List<String> unfold(String ics) {
        List<String> lines = new ArrayList<>();
        for (String raw : ics.split("\\r?\\n")) {
            if ((raw.startsWith(" ") || raw.startsWith("\t")) && !lines.isEmpty()) {
                int last = lines.size() - 1;
                lines.set(last, lines.get(last) + raw.substring(1));
            } else {
                lines.add(raw);
            }
        }
        return lines;
    }

    private static LocalDate extractDate(String line) {
        int colon = line.indexOf(':');
        if (colon < 0) {
            return null;
        }
        String value = line.substring(colon + 1).trim();
        if (value.length() < 8) {
            return null;
        }
        String datePart = value.substring(0, 8);
        try {
            return LocalDate.parse(datePart, BASIC);
        } catch (RuntimeException e) {
            return null;
        }
    }
}
