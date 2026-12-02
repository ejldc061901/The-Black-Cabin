package com.blackcabin.service.ical;

import com.blackcabin.config.AppProperties;
import com.blackcabin.domain.entity.BlockedDate;
import com.blackcabin.domain.enums.BlockedDateSource;
import com.blackcabin.repository.BlockedDateRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

@Service
public class IcalSyncService {

    private static final Logger log = LoggerFactory.getLogger(IcalSyncService.class);

    private final AppProperties properties;
    private final BlockedDateRepository blockedDateRepository;
    private final IcalParser parser;

    public IcalSyncService(AppProperties properties,
                           BlockedDateRepository blockedDateRepository,
                           IcalParser parser) {
        this.properties = properties;
        this.blockedDateRepository = blockedDateRepository;
        this.parser = parser;
    }

    @Transactional
    public int sync() {
        String feeds = properties.ical() == null ? null : properties.ical().feeds();
        if (feeds == null || feeds.isBlank()) {
            return 0;
        }
        RestClient client = RestClient.create();
        Set<LocalDate> imported = new TreeSet<>();
        for (String feed : feeds.split(",")) {
            String url = feed.trim();
            if (url.isEmpty()) {
                continue;
            }
            try {
                String body = client.get().uri(url).retrieve().body(String.class);
                for (IcalParser.DateRange range : parser.parse(body)) {
                    for (LocalDate day = range.start(); day.isBefore(range.end()); day = day.plusDays(1)) {
                        imported.add(day);
                    }
                }
            } catch (RuntimeException e) {
                log.warn("iCal feed could not be read: {}", hostOf(url));
            }
        }
        blockedDateRepository.deleteBySource(BlockedDateSource.ICAL);
        for (LocalDate day : imported) {
            if (!blockedDateRepository.existsByDate(day)) {
                blockedDateRepository.save(new BlockedDate(day, "Imported from iCal", BlockedDateSource.ICAL));
            }
        }
        log.info("iCal sync imported {} blocked dates", imported.size());
        return imported.size();
    }

    @Scheduled(cron = "0 0 * * * *")
    public void scheduledSync() {
        try {
            sync();
        } catch (RuntimeException e) {
            log.warn("Scheduled iCal sync failed");
        }
    }

    private static String hostOf(String url) {
        try {
            return java.net.URI.create(url).getHost();
        } catch (RuntimeException e) {
            return "unknown";
        }
    }
}
