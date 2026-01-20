package com.marketing.instaseed.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "instagram_profiles", indexes = {
        @Index(name = "idx_username", columnList = "username"),
        @Index(name = "idx_account_type", columnList = "accountType"),
        @Index(name = "idx_tag", columnList = "sourceTag")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstagramProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    private String fullName;

    @Column(length = 2000)
    private String bio;

    private String profilePictureUrl;

    private String externalUrl;

    private Integer followersCount;

    private Integer followingCount;

    private Integer postsCount;

    @Enumerated(EnumType.STRING)
    private AccountType accountType;

    private Boolean isVerified;

    private Boolean isBusinessAccount;

    private String businessCategory;

    private String contactEmail;

    private String contactPhone;

    private String businessAddress;

    @Column(nullable = false)
    private String sourceTag;

    @Column(nullable = false)
    private LocalDateTime scrapedAt;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        scrapedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum AccountType {
        PERSONAL,
        BUSINESS,
        CREATOR,
        UNKNOWN
    }
}
