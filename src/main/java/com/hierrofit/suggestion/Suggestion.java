package com.hierrofit.suggestion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "suggestions")
public class Suggestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2000)
    private String text;

    @Column(length = 254)
    private String email;

    @Column(nullable = false)
    private Instant createdAt;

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
