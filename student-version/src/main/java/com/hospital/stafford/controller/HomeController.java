package com.hospital.stafford.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Value("${app.version:1.0.4-SNAPSHOT}")
    private String appVersion;

    @GetMapping("/")
    public String index() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("pageTitle", "Dashboard - New Stafford Hospital");
        model.addAttribute("appVersion", appVersion);
        return "dashboard";
    }
}
