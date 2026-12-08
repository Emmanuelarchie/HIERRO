package com.hierrofit.suggestion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Saves suggestions and emails you an alert for each one.
 *
 * Simpler than EnquiryEmailService on purpose: a suggestion is always saved in the
 * database first, so if the alert email fails you can still read it there.
 * That's why there's no retry job here.
 */
@Service
public class SuggestionService {

    private static final Logger log = LoggerFactory.getLogger(SuggestionService.class);

    private final SuggestionRepository repository;
    private final JavaMailSender mailSender;
    private final String from;
    private final String owner;

    public SuggestionService(SuggestionRepository repository,
                             JavaMailSender mailSender,
                             @Value("${hierrofit.mail.from}") String from,
                             @Value("${hierrofit.mail.owner}") String owner) {
        this.repository = repository;
        this.mailSender = mailSender;
        this.from = from;
        this.owner = owner;
    }

    /** Saves the suggestion and returns it (with its new id). */
    public Suggestion save(SuggestionForm form) {
        Suggestion saved = repository.save(new Suggestion(
                form.text().trim(),
                blankToNull(form.email())));
        // Log the id only, never the text or email (keeps personal data out of log files).
        log.info("Saved suggestion {}", saved.getId());
        return saved;
    }

    /**
     * Emails you the suggestion, in the background (@Async) so the visitor doesn't wait.
     * Called by the controller AFTER save(). (Calling it from inside this class would skip
     * the @Async, because Spring adds that behaviour only to calls coming from outside.)
     */
    @Async
    public void sendAlert(Long suggestionId) {
        if (from == null || from.isBlank()) {
            log.warn("Suggestion alert not sent: MAIL_USERNAME isn't set");
            return;
        }
        repository.findById(suggestionId).ifPresent(s -> {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(from);
                message.setTo(owner);
                // If they left an email, "Reply" in your inbox goes straight to them.
                if (s.getEmail() != null) {
                    message.setReplyTo(s.getEmail());
                }
                message.setSubject("New HIERROFIT suggestion #" + s.getId());
                message.setText("""
                        New suggestion #%d

                        Email: %s

                        %s
                        """.formatted(
                        s.getId(),
                        s.getEmail() == null ? "- (anonymous)" : s.getEmail(),
                        s.getText()));
                mailSender.send(message);
            } catch (MailException e) {
                log.warn("Could not email suggestion {}: {}", s.getId(), e.getMessage());
            }
        });
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
