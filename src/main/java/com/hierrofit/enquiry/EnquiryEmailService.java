package com.hierrofit.enquiry;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.Context;

import java.time.Duration;
import java.time.Instant;

@Service
public class EnquiryEmailService {

    private static final Logger log = LoggerFactory.getLogger(EnquiryEmailService.class);
    private static final int MAX_ATTEMPTS = 5;

    private final EnquiryRepository repository;
    private final JavaMailSender mailSender;
    private final ITemplateEngine templateEngine;
    private final String from;
    private final String owner;

    public EnquiryEmailService(EnquiryRepository repository,
                               JavaMailSender mailSender,
                               ITemplateEngine templateEngine,
                               @Value("${hierrofit.mail.from}") String from,
                               @Value("${hierrofit.mail.owner}") String owner) {
        this.repository = repository;
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.from = from;
        this.owner = owner;
    }

    @Async
    public void sendEmailsFor(Long enquiryId) {
        repository.findById(enquiryId).ifPresent(this::trySend);
    }

    @Scheduled(fixedDelayString = "PT5M", initialDelayString = "PT1M")
    public void retryPending() {
        Instant before = Instant.now().minus(Duration.ofMinutes(2));
        for (Enquiry enquiry : repository.findPendingEmails(MAX_ATTEMPTS, before)) {
            log.info("Retrying emails for enquiry {}", enquiry.getId());
            trySend(enquiry);
        }
    }

    private void trySend(Enquiry enquiry) {
        if (from == null || from.isBlank()) {
            log.warn("Email not configured (MAIL_USERNAME missing): enquiry {} saved, emails pending", enquiry.getId());
            return;
        }
        enquiry.recordEmailAttempt();
        try {
            if (!enquiry.isThankYouSent()) {
                sendThankYou(enquiry);
                enquiry.markThankYouSent();
            }
            if (!enquiry.isOwnerNotified()) {
                sendOwnerAlert(enquiry);
                enquiry.markOwnerNotified();
            }
            log.info("Emails sent for enquiry {}", enquiry.getId());
        } catch (MailException | MessagingException e) {
            log.warn("Email failed for enquiry {} (attempt {}): {}",
                    enquiry.getId(), enquiry.getEmailAttempts(), e.getMessage());
        } finally {
            repository.save(enquiry);
        }
    }

    private void sendThankYou(Enquiry enquiry) throws MessagingException {
        Context ctx = new Context();
        ctx.setVariable("name", enquiry.getName());
        String html = templateEngine.process("email/thank-you", ctx);

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
        try {
            helper.setFrom(from, "HIERROFIT");
        } catch (java.io.UnsupportedEncodingException e) {
            helper.setFrom(from);
        }
        helper.setTo(enquiry.getEmail());
        helper.setSubject("Thanks for getting in touch with HIERROFIT");
        helper.setText(html, true);
        mailSender.send(message);
    }

    private void sendOwnerAlert(Enquiry enquiry) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
        helper.setFrom(from);
        helper.setTo(owner);
        helper.setReplyTo(enquiry.getEmail());
        helper.setSubject("New HIERROFIT " + valueOrDash(enquiry.getRole()) + ": " + enquiry.getName());
        helper.setText("""
                New enquiry #%d

                Name:   %s
                Email:  %s
                Role:     %s
                Location: %s
                Goal:   %s

                Source:   %s
                Campaign: %s
                Referrer: %s
                Received: %s
                """.formatted(
                enquiry.getId(),
                enquiry.getName(),
                enquiry.getEmail(),
                valueOrDash(enquiry.getRole()),
                valueOrDash(enquiry.getLocation()),
                valueOrDash(enquiry.getGoal()),
                valueOrDash(enquiry.getUtmSource()),
                valueOrDash(enquiry.getUtmCampaign()),
                valueOrDash(enquiry.getReferrer()),
                enquiry.getCreatedAt()));
        mailSender.send(message);
    }

    private static String valueOrDash(String s) {
        return (s == null || s.isBlank()) ? "-" : s;
    }
}
