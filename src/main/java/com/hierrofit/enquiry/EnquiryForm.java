package com.hierrofit.enquiry;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EnquiryForm(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @Size(max = 2000) String goal,
        @NotBlank @Pattern(regexp = "client|nutrition|gp|coach|founder|other") String role,
        @Size(max = 120) String location,
        @Size(max = 100) String utmSource,
        @Size(max = 100) String utmCampaign,
        @Size(max = 500) String referrer,
        String website
) {
}
