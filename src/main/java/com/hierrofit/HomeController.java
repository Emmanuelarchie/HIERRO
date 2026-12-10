package com.hierrofit;

import com.hierrofit.enquiry.Enquiry;
import com.hierrofit.enquiry.EnquiryEmailService;
import com.hierrofit.enquiry.EnquiryForm;
import com.hierrofit.enquiry.EnquiryRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class HomeController {

    private static final Logger log = LoggerFactory.getLogger(HomeController.class);

    private final EnquiryRepository enquiryRepository;
    private final EnquiryEmailService emailService;

    public HomeController(EnquiryRepository enquiryRepository, EnquiryEmailService emailService) {
        this.enquiryRepository = enquiryRepository;
        this.emailService = emailService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @PostMapping("/contact")
    public String contact(@Valid @ModelAttribute EnquiryForm form, BindingResult errors) {
        if (form.website() != null && !form.website().isBlank()) {
            log.info("Ignored a spam submission (honeypot filled)");
            return "redirect:/?sent#contact";
        }
        if (errors.hasErrors()) {
            return "redirect:/?error#contact";
        }

        Enquiry enquiry = enquiryRepository.save(new Enquiry(
                form.name().trim(),
                form.email().trim(),
                trimOrNull(form.goal()),
                form.role(),
                trimOrNull(form.location()),
                trimOrNull(form.utmSource()),
                trimOrNull(form.utmCampaign()),
                trimOrNull(form.referrer())));
        log.info("Saved enquiry {} (source: {})", enquiry.getId(), enquiry.getUtmSource());

        emailService.sendEmailsFor(enquiry.getId());
        return "redirect:/?sent#contact";
    }

    private static String trimOrNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
