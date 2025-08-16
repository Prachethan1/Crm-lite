package com.crm_backend.crm.lead;

import com.crm_backend.crm.user.User;
import jakarta.persistence.*;
//import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
//import org.hibernate.dialect.PostgreSQLEnumJdbcType;
import org.hibernate.type.SqlTypes;

import java.time.*;

@Entity @Table(name="lead")
public class Lead {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;

    @Column(nullable=false) private String name;
    private String company;
    private String email;
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "lead_status", nullable = false)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM) // Tells Hibernate to use PostgreSQL enum
    private LeadStatus status = LeadStatus.NEW;
    @Column(name="next_follow_up") private LocalDate nextFollowUp;

    @Column(name="created_at", nullable=false) private Instant createdAt = Instant.now();
    @Column(name="updated_at", nullable=false) private Instant updatedAt = Instant.now();

    @ManyToOne @JoinColumn(name="created_by") private User createdBy;

    @PreUpdate public void touch(){ this.updatedAt = Instant.now(); }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LeadStatus getStatus() {
        return status;
    }

    public void setStatus(LeadStatus status) {
        this.status = status;
    }

    public LocalDate getNextFollowUp() {
        return nextFollowUp;
    }

    public void setNextFollowUp(LocalDate nextFollowUp) {
        this.nextFollowUp = nextFollowUp;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }
}
