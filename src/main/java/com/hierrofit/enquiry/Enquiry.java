package com.hierrofit.enquiry;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * One enquiry from the contact form = one row in the "enquiries" table.
 *
 * @Entity tells Spring Data JPA "this class is a database table".
 * Each field below becomes a column. Hibernate creates the table for us
 * (because of spring.jpa.hibernate.ddl-auto=update).
 */
@Entity
@Table(name = "enquiries")
public class Enquiry {

    // The row's unique number (1, 2, 3...). The database picks it automatically.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // What the customer typed in. Lengths match the limits checked in EnquiryForm.
    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(length = 2000)
    private String goal;

    // "client", "coach" or "founder". Lets you COUNT sign-ups of each kind:
    //   SELECT role, COUNT(*) FROM enquiries GROUP BY role;
    // That count is traction evidence for the visa. Older rows (before this column existed) are empty.
    @Column(length = 20)
    private String role;

    // Where they are, e.g. "Manchester, UK". Shows where demand comes from.
    @Column(length = 120)
    private String location;

    // MARKETING DATA: where the visitor came from, e.g. source "instagram", campaign "bio".
    // Read from the link's ?utm_source=...&utm_campaign=... tags. Lets you see which ads bring leads.
    @Column(length = 100)
    private String utmSource;

    @Column(length = 100)
    private String utmCampaign;

    // The website that linked to you (e.g. https://www.instagram.com/), if the browser shares it.
    @Column(length = 500)
    private String referrer;

    @Column(nullable = false)
    private Instant createdAt;

    // OUTBOX PATTERN: these flags record whether each email has been sent.
    // If an email fails (e.g. Gmail is down), the flag stays false and the
    // scheduled retry job in EnquiryEmailService tries again later. No lead is forgotten.
    @Column(nullable = false)
    private boolean thankYouSent = false;

    @Column(nullable = false)
    private boolean ownerNotified = false;

    // How many times we've tried to send. We stop retrying after a few attempts
    // so a permanently bad address doesn't get retried forever.
    @Column(nullable = false)
    private int emailAttempts = 0;

    // JPA needs an empty constructor to load rows from the database.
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

    // Getters: let other classes read the values.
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

    // Only the email flags change after an enquiry is created.
    public void markThankYouSent() { this.thankYouSent = true; }
    public void markOwnerNotified() { this.ownerNotified = true; }
    public void recordEmailAttempt() { this.emailAttempts++; }
}
