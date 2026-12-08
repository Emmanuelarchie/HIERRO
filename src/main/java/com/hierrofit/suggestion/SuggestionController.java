package com.hierrofit.suggestion;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Receives the "Help shape HIERROFIT" form (POST /suggest).
 * Its own controller, so HomeController stays focused on the homepage and enquiries.
 */
@Controller
public class SuggestionController {

    private static final Logger log = LoggerFactory.getLogger(SuggestionController.class);

    private final SuggestionService suggestionService;

    public SuggestionController(SuggestionService suggestionService) {
        this.suggestionService = suggestionService;
    }

    @PostMapping("/suggest")
    public String suggest(@Valid @ModelAttribute SuggestionForm form, BindingResult errors) {
        // Spam trap: pretend it worked, save nothing.
        if (form.website() != null && !form.website().isBlank()) {
            log.info("Ignored a spam suggestion (honeypot filled)");
            return "redirect:/?suggested#suggest";
        }
        // e.g. empty idea or a badly typed email
        if (errors.hasErrors()) {
            return "redirect:/?suggestError#suggest";
        }
        Suggestion saved = suggestionService.save(form);
        suggestionService.sendAlert(saved.getId()); // background email to you
        return "redirect:/?suggested#suggest";
    }
}
