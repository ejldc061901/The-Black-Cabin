package com.blackcabin.service.ical;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class IcalParserTest {

    private final IcalParser parser = new IcalParser();

    @Test
    void parsesDateOnlyEvents() {
        String ics = """
                BEGIN:VCALENDAR
                BEGIN:VEVENT
                UID:abc
                DTSTART;VALUE=DATE:20261210
                DTEND;VALUE=DATE:20261213
                END:VEVENT
                END:VCALENDAR
                """;

        List<IcalParser.DateRange> ranges = parser.parse(ics);

        assertThat(ranges).hasSize(1);
        assertThat(ranges.get(0).start()).isEqualTo(LocalDate.of(2026, 12, 10));
        assertThat(ranges.get(0).end()).isEqualTo(LocalDate.of(2026, 12, 13));
    }

    @Test
    void parsesDateTimesAndUnfoldsLines() {
        String ics = "BEGIN:VEVENT\r\nDTSTART:20261210T140000Z\r\nDESCRIPTION:long\r\n text\r\n"
                + "DTEND:20261211T110000Z\r\nEND:VEVENT\r\n";

        List<IcalParser.DateRange> ranges = parser.parse(ics);

        assertThat(ranges).hasSize(1);
        assertThat(ranges.get(0).start()).isEqualTo(LocalDate.of(2026, 12, 10));
        assertThat(ranges.get(0).end()).isEqualTo(LocalDate.of(2026, 12, 11));
    }

    @Test
    void defaultsMissingEndToNextDay() {
        String ics = "BEGIN:VEVENT\nDTSTART;VALUE=DATE:20261210\nEND:VEVENT\n";

        List<IcalParser.DateRange> ranges = parser.parse(ics);

        assertThat(ranges).hasSize(1);
        assertThat(ranges.get(0).end()).isEqualTo(LocalDate.of(2026, 12, 11));
    }

    @Test
    void ignoresEmptyInput() {
        assertThat(parser.parse(null)).isEmpty();
        assertThat(parser.parse("  ")).isEmpty();
    }
}
