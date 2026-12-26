package com.makers.marketplace.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(name = "uk_users_email", columnNames = "email")
})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(length = 120)
    private String storeName;

    @Column(length = 1000)
    private String storeDescription;

    @ElementCollection
    @CollectionTable(name = "seller_category_tags", joinColumns = @JoinColumn(name = "seller_id"))
    @Column(name = "tag", nullable = false, length = 40)
    private List<String> categoryTags = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected User() {
    }

    public User(String email, String passwordHash, String fullName, String storeName, Role role) {
        this.email = email.toLowerCase().trim();
        this.passwordHash = passwordHash;
        this.fullName = fullName.trim();
        this.storeName = storeName != null ? storeName.trim() : null;
        this.role = role;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public String getStoreName() { return storeName; }
    public String getStoreDescription() { return storeDescription; }
    public List<String> getCategoryTags() { return List.copyOf(categoryTags); }
    public Role getRole() { return role; }
    public Instant getCreatedAt() { return createdAt; }

    public void setFullName(String fullName) { this.fullName = fullName.trim(); }
    public void setEmail(String email) { this.email = email.trim().toLowerCase(); }
    public void setStoreName(String storeName) { this.storeName = storeName != null ? storeName.trim() : null; }
    public void setStoreDescription(String storeDescription) { this.storeDescription = storeDescription != null ? storeDescription.trim() : null; }
    public void setCategoryTags(List<String> categoryTags) {
        this.categoryTags = categoryTags == null ? new ArrayList<>() : new ArrayList<>(categoryTags);
    }
}
