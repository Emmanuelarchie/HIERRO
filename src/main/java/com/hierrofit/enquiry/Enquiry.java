package com.hierrofit.enquiry;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "enquiries")
public class Enquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(length = 2000)
    private String goal;

    @Column(length = 20)
    private String role;

    @Column(length = 120)
    private String location;

    @Column(length = 100)
    private String utmSource;

    @Column(length = 100)
    private String utmCampaign;

    @Column(length = 500)
    private String referrer;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private boolean thankYouSent = false;

    @Column(nullable = false)
    private boolean ownerNotified = false;

    @Column(nullable = false)
    private int emailAttempts = 0;

    protected Enquiry() {
    }

    public Enquiry(String name, String email, String goal, String role, String location,
                   String utmSource, String utmCampaign, String referrer) {
        this.name = name;
        this.email = email;
        this.goal = goal;
        this.role = role;
        this.location = location;
        this.utmSource = utmSource;
        this.utmCampaign = utmCampaign;
        this.referrer = referrer;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getGoal() { return goal; }
    public String getRole() { return role; }
    public String getLocation() { return location; }
    public String getUtmSource() { return utmSource; }
    public String getUtmCampaign() { return utmCampaign; }
    public String getReferrer() { return referrer; }
    public Instant getCreatedAt() { return createdAt; }
    public boolean isThankYouSent() { return thankYouSent; }
    public boolean isOwnerNotified() { return ownerNotified; }
    public int getEmailAttempts() { return emailAttempts; }

    public void markThankYouSent() { this.thankYouSent = true; }
    public void markOwnerNotified() { this.ownerNotified = true; }
    public void recordEmailAttempt() { this.emailAttempts++; }
}
