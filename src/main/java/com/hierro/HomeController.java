package com.hierro;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private static final Logger log = LoggerFactory.getLogger(HomeController.class);

    // Shows the homepage: src/main/resources/templates/index.html
    @GetMapping("/")
    public String home() {
        return "index";
    }

    // Receives the contact form. For now it just logs the message;
    // on Day 4 we'll send it to your email instead.
    @PostMapping("/contact")
    public String contact(@RequestParam String name,
                          @RequestParam String email,
                          @RequestParam(required = false) String goal) {
        log.info("New enquiry from {} <{}>: {}", name, email, goal);
        return "redirect:/?sent#contact";
    }
}
