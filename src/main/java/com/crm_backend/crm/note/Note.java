package com.crm_backend.crm.note;

import com.crm_backend.crm.lead.Lead;
import com.crm_backend.crm.user.User;
import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="note")
public class Note {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="lead_id") private Lead lead;
    @ManyToOne(optional=false) @JoinColumn(name="author_id") private User author;
    @Column(columnDefinition="text", nullable=false) private String body;
    @Column(name="created_at", nullable=false) private Instant createdAt = Instant.now();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Lead getLead() {
        return lead;
    }

    public void setLead(Lead lead) {
        this.lead = lead;
    }

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}

