package org.example.hospital.controller;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @Value("${spring.profiles.active:default}")
    private String activeProfile;

    @GetMapping("/")
    public String home(Model model){
        model.addAttribute("activeProfile", activeProfile);
        return "home";
    }
}
