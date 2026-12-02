package com.blackcabin.web;

import com.blackcabin.domain.entity.Booking;
import com.blackcabin.domain.entity.CabinPhoto;
import com.blackcabin.domain.entity.CabinSettings;
import com.blackcabin.domain.enums.BookingStatus;
import com.blackcabin.repository.CabinPhotoRepository;
import com.blackcabin.service.AvailabilitySyncService;
import com.blackcabin.service.BookingService;
import com.blackcabin.service.CabinSettingsService;
import com.blackcabin.service.ical.IcalSyncService;
import com.blackcabin.service.storage.FileStorageService;
import com.blackcabin.service.storage.StoredFile;
import com.blackcabin.web.dto.SettingsForm;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final BookingService bookingService;
    private final CabinSettingsService settingsService;
    private final AvailabilitySyncService availabilitySyncService;
    private final FileStorageService fileStorageService;
    private final IcalSyncService icalSyncService;
    private final CabinPhotoRepository photoRepository;
    private final Clock clock;

    public AdminController(BookingService bookingService,
                           CabinSettingsService settingsService,
                           AvailabilitySyncService availabilitySyncService,
                           FileStorageService fileStorageService,
                           IcalSyncService icalSyncService,
                           CabinPhotoRepository photoRepository,
                           Clock clock) {
        this.bookingService = bookingService;
        this.settingsService = settingsService;
        this.availabilitySyncService = availabilitySyncService;
        this.fileStorageService = fileStorageService;
        this.icalSyncService = icalSyncService;
        this.photoRepository = photoRepository;
        this.clock = clock;
    }

    @GetMapping
    public String dashboard(Model model) {
        List<Booking> bookings = bookingService.all();
        List<Booking> confirmed = bookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED)
                .toList();
        BigDecimal revenue = confirmed.stream()
                .map(Booking::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        LocalDate today = LocalDate.now(clock);
        long upcoming = confirmed.stream().filter(b -> !b.getCheckIn().isBefore(today)).count();
        CabinSettings settings = settingsService.get();

        model.addAttribute("bookings", bookings);
        model.addAttribute("confirmedCount", confirmed.size());
        model.addAttribute("revenue", revenue);
        model.addAttribute("upcomingCount", upcoming);
        model.addAttribute("blockedDates", availabilitySyncService.upcoming());
        model.addAttribute("photos", photoRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("settingsForm", toForm(settings));
        model.addAttribute("today", today);
        return "admin/dashboard";
    }

    @PostMapping("/settings")
    public String saveSettings(@Valid @ModelAttribute("settingsForm") SettingsForm form,
                               BindingResult binding,
                               RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            redirect.addFlashAttribute("error", binding.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin";
        }
        settingsService.update(form.getBaseRate(), form.getCleaningFee(), form.getServiceFeePct(),
                form.getWeekendSurchargePct(), form.getCheckInTime(), form.getCheckOutTime(),
                form.getMaxGuests());
        redirect.addFlashAttribute("message", "Settings saved.");
        return "redirect:/admin";
    }

    @PostMapping("/blocked-dates")
    public String blockDate(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                            @RequestParam(required = false) String reason,
                            RedirectAttributes redirect) {
        try {
            availabilitySyncService.block(date, reason == null || reason.isBlank() ? "Blocked by host" : reason);
            redirect.addFlashAttribute("message", "Date blocked.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/blocked-dates/delete")
    public String unblockDate(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                              RedirectAttributes redirect) {
        availabilitySyncService.unblock(date);
        redirect.addFlashAttribute("message", "Date unblocked.");
        return "redirect:/admin";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelBooking(@PathVariable UUID id, RedirectAttributes redirect) {
        try {
            bookingService.cancel(id);
            redirect.addFlashAttribute("message", "Booking cancelled.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/photos")
    public String uploadPhoto(@RequestParam("file") MultipartFile file,
                              @RequestParam(required = false) String caption,
                              @RequestParam(required = false) String tag,
                              RedirectAttributes redirect) {
        try {
            StoredFile stored = fileStorageService.store(file);
            photoRepository.save(new CabinPhoto(stored.url(),
                    caption == null || caption.isBlank() ? "Cabin photo" : caption.trim(),
                    tag == null || tag.isBlank() ? "CABIN" : tag.trim().toUpperCase()));
            redirect.addFlashAttribute("message", "Photo uploaded.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/ical/sync")
    public String syncIcal(RedirectAttributes redirect) {
        try {
            int imported = icalSyncService.sync();
            redirect.addFlashAttribute("message", "iCal sync imported " + imported + " blocked dates.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", "iCal sync failed.");
        }
        return "redirect:/admin";
    }

    private static SettingsForm toForm(CabinSettings settings) {
        SettingsForm form = new SettingsForm();
        form.setBaseRate(settings.getBaseRate());
        form.setCleaningFee(settings.getCleaningFee());
        form.setServiceFeePct(settings.getServiceFeePct());
        form.setWeekendSurchargePct(settings.getWeekendSurchargePct());
        form.setCheckInTime(settings.getCheckInTime());
        form.setCheckOutTime(settings.getCheckOutTime());
        form.setMaxGuests(settings.getMaxGuests());
        return form;
    }
}
