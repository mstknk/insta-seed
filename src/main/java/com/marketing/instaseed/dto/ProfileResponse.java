package com.marketing.instaseed.dto;

import com.marketing.instaseed.entity.InstagramProfile;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfileResponse {

    private Long id;
    private String username;
    private String fullName;
    private String bio;
    private String profilePictureUrl;
    private String externalUrl;
    private Integer followersCount;
    private Integer followingCount;
    private Integer postsCount;
    private String accountType;
    private Boolean isVerified;
    private Boolean isBusinessAccount;
    private String businessCategory;
    private String contactEmail;
    private String contactPhone;
    private String businessAddress;
    private String sourceTag;
    private LocalDateTime scrapedAt;

    public static ProfileResponse fromEntity(InstagramProfile profile) {
        return ProfileResponse.builder()
                .id(profile.getId())
                .username(profile.getUsername())
                .fullName(profile.getFullName())
                .bio(profile.getBio())
                .profilePictureUrl(profile.getProfilePictureUrl())
                .externalUrl(profile.getExternalUrl())
                .followersCount(profile.getFollowersCount())
                .followingCount(profile.getFollowingCount())
                .postsCount(profile.getPostsCount())
                .accountType(profile.getAccountType() != null ? profile.getAccountType().name() : null)
                .isVerified(profile.getIsVerified())
                .isBusinessAccount(profile.getIsBusinessAccount())
                .businessCategory(profile.getBusinessCategory())
                .contactEmail(profile.getContactEmail())
                .contactPhone(profile.getContactPhone())
                .businessAddress(profile.getBusinessAddress())
                .sourceTag(profile.getSourceTag())
                .scrapedAt(profile.getScrapedAt())
                .build();
    }
}
