package com.blackcabin.config;

import com.blackcabin.domain.entity.AdminUser;
import com.blackcabin.domain.entity.BlockedDate;
import com.blackcabin.domain.entity.Booking;
import com.blackcabin.domain.enums.BlockedDateSource;
import com.blackcabin.domain.enums.PaymentProvider;
import com.blackcabin.repository.AdminUserRepository;
import com.blackcabin.repository.BlockedDateRepository;
import com.blackcabin.repository.BookingRepository;
import com.blackcabin.service.CabinSettingsService;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final AdminUserRepository adminUserRepository;
    private final BookingRepository bookingRepository;
    private final BlockedDateRepository blockedDateRepository;
    private final CabinSettingsService settingsService;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties properties;
    private final Clock clock;

    public DataSeeder(AdminUserRepository adminUserRepository,
                      BookingRepository bookingRepository,
                      BlockedDateRepository blockedDateRepository,
                      CabinSettingsService settingsService,
                      PasswordEncoder passwordEncoder,
                      AppProperties properties,
                      Clock clock) {
        this.adminUserRepository = adminUserRepository;
        this.bookingRepository = bookingRepository;
        this.blockedDateRepository = blockedDateRepository;
        this.settingsService = settingsService;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        settingsService.get();
        seedAdmin();
        if (properties.seedDemoData()) {
            seedDemoData();
        }
    }

    private void seedAdmin() {
        if (adminUserRepository.count() > 0) {
            return;
        }
        String username = properties.admin().username();
        String password = properties.admin().password();
        if (password == null || password.isBlank()) {
            log.warn("Admin login disabled: set ADMIN_PASSWORD to enable /admin access.");
            return;
        }
        adminUserRepository.save(new AdminUser(username, passwordEncoder.encode(password), "ADMIN", true));
        log.info("Seeded admin user '{}'.", username);
    }

    private void seedDemoData() {
        if (bookingRepository.count() > 0) {
            return;
        }
        LocalDate start = LocalDate.now(clock).plusDays(30);
        Booking sample = new Booking(
                "BC-SAMPLE01",
                "Sample Guest",
                "0917 000 0000",
                "sample@example.invalid",
                "Demo booking seeded for local development.",
                start,
                start.plusDays(2),
                2,
                2,
                new BigDecimal("10400.00"),
                PaymentProvider.FAKE);
        sample.markConfirmed();
        bookingRepository.save(sample);
        blockedDateRepository.save(new BlockedDate(
                LocalDate.now(clock).plusDays(45), "Maintenance (demo)", BlockedDateSource.ADMIN));
        log.info("Seeded demo booking data.");
    }
}
