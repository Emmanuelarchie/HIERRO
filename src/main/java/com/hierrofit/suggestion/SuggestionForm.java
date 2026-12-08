package com.hierrofit.suggestion;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * What the "Help shape HIERROFIT" form sends. Same idea as EnquiryForm:
 * validation rules are checked before anything is saved.
 */
public record SuggestionForm(
        // The idea: required, up to 2000 characters.
        @NotBlank @Size(max = 2000) String text,
        // Optional email. @Email lets an empty value through, and checks it if one is typed.
        @Email @Size(max = 254) String email,
        // SPAM TRAP (honeypot), same as the contact form: people leave it empty, bots fill it.
        String website
) {
}
