package com.hierrofit.enquiry;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * What the contact form sends us. Spring fills these fields from the form inputs
 * with matching names (name="name", name="email"...).
 *
 * The @-annotations are VALIDATION rules, checked before anything is saved.
 * Never trust what a browser sends: anyone can submit anything to /contact.
 *
 * A "record" is a short way to write a class that just holds values.
 */
public record EnquiryForm(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @Size(max = 2000) String goal,
        // WHO is signing up: "client" (wants a trainer), "nutrition" (wants a meal plan),
        // "gp" (wants private GP services), "coach" (wants to join), "founder" (wants to train
        // with Emmanuel) or "other". @Pattern rejects anything else, so new options must be added here.
        @NotBlank @Pattern(regexp = "client|nutrition|gp|coach|founder|other") String role,
        // City and country, so we know where demand is (optional).
        @Size(max = 120) String location,
        // Hidden fields filled in by the page's JavaScript (marketing data).
        @Size(max = 100) String utmSource,
        @Size(max = 100) String utmCampaign,
        @Size(max = 500) String referrer,
        // SPAM TRAP ("honeypot"): a field hidden from people. Real visitors leave it empty;
        // spam bots fill in every field. If it has a value, we quietly ignore the submission.
        String website
) {
}
