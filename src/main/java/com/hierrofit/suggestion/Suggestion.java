package com.hierrofit.suggestion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * One idea from the "Help shape HIERROFIT" box = one row in the "suggestions" table.
 *
 * ANONYMOUS BY DESIGN: we store only the idea, an optional email
 * (only if they want a reply) and the time. No name, no IP address,
 * and no link to enquiries. Less personal data = less to protect under UK GDPR.
 *
 * Handy SQL:
 *   SELECT created_at, text FROM suggestions ORDER BY created_at DESC;
 *   SELECT COUNT(*) FROM suggestions;
 */
@Entity
@Table(name = "suggestions")
public class Suggestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The idea itself (required).
    @Column(nullable = false, length = 2000)
    private String text;

    // Optional: only filled in if they'd like a reply. Then it's no longer anonymous.
    @Column(length = 254)
    private String email;

    @Column(nullable = false)
    private Instant createdAt;

    // JPA needs an empty constructor to load rows from the database.
    protected Suggestion() {
    }

    public Suggestion(String text, String email) {
        this.text = text;
        this.email = email;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getText() { return text; }
    public String getEmail() { return email; }
    public Instant getCreatedAt() { return createdAt; }
}
