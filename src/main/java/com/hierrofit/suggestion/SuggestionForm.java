package com.hierrofit.suggestion;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SuggestionForm(
        @NotBlank @Size(max = 2000) String text,
        @Email @Size(max = 254) String email,
        String website
) {
}
