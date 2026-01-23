package com.marketing.instaseed.model;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class InstagramProfile {

    private String username;
    private String fullName;
    private String bio;
    private String profilePictureUrl;
    private String externalUrl;
    private Integer followersCount;
    private Integer followingCount;
    private Integer postsCount;
    private AccountType accountType;
    private Boolean isVerified;
    private Boolean isBusinessAccount;
    private String businessCategory;
    private String contactEmail;
    private String contactPhone;
    private String businessAddress;
    private String sourceTag;
    private LocalDateTime scrapedAt;

    public enum AccountType {
        PERSONAL,
        BUSINESS,
        CREATOR,
        UNKNOWN
    }
}
