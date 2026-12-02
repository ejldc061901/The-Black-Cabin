package com.blackcabin.web;

import com.blackcabin.config.CabinInfo;
import com.blackcabin.domain.entity.CabinSettings;
import com.blackcabin.service.CabinSettingsService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {

    private final CabinSettingsService settingsService;
    private final CabinInfo cabin;
    private final FormatUtils format;

    public GlobalModelAdvice(CabinSettingsService settingsService, CabinInfo cabin, FormatUtils format) {
        this.settingsService = settingsService;
        this.cabin = cabin;
        this.format = format;
    }

    @ModelAttribute("cabin")
    public CabinInfo cabin() {
        return cabin;
    }

    @ModelAttribute("settings")
    public CabinSettings settings() {
        return settingsService.get();
    }

    @ModelAttribute("fmt")
    public FormatUtils format() {
        return format;
    }

    @ModelAttribute("year")
    public int year() {
        return java.time.LocalDate.now().getYear();
    }
}
