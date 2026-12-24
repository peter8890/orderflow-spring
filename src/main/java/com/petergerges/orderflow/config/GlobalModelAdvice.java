package com.petergerges.orderflow.config;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@ControllerAdvice
public class GlobalModelAdvice {

    private final AdminProperties admin;

    public GlobalModelAdvice(AdminProperties admin) {
        this.admin = admin;
    }

    @ModelAttribute
    public void common(Model model) {
        model.addAttribute("adminName", admin.getDisplayName());
        model.addAttribute("todayLabel",
                LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE، d MMMM yyyy", new Locale("ar"))));
    }
}
