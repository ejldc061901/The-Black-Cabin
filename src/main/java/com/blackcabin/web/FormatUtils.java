package com.blackcabin.web;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component("fmt")
public class FormatUtils {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm", Locale.ENGLISH);

    public String money(BigDecimal value) {
        if (value == null) {
            return "\u20b10";
        }
        DecimalFormat format = new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.US));
        return "\u20b1" + format.format(value);
    }

    public String date(LocalDate value) {
        return value == null ? "" : DATE.format(value);
    }

    public String dateTime(Instant value) {
        return value == null ? "" : DATE_TIME.format(value.atZone(ZoneId.systemDefault()));
    }

    public String iso(LocalDate value) {
        return value == null ? "" : value.toString();
    }
}
