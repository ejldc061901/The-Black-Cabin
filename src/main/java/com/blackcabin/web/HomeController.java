package com.blackcabin.web;

import com.blackcabin.repository.CabinPhotoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final CabinPhotoRepository photoRepository;

    public HomeController(CabinPhotoRepository photoRepository) {
        this.photoRepository = photoRepository;
    }

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/gallery")
    public String gallery(Model model) {
        model.addAttribute("photos", photoRepository.findAllByOrderByCreatedAtDesc());
        return "gallery";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
