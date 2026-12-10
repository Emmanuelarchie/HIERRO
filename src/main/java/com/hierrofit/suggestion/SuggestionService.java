package com.hierrofit.suggestion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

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

    public Suggestion save(SuggestionForm form) {
        Suggestion saved = repository.save(new Suggestion(
                form.text().trim(),
                blankToNull(form.email())));
        log.info("Saved suggestion {}", saved.getId());
        return saved;
    }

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
